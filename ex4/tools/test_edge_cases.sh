#!/bin/bash
# ==============================================================================
# Edge-Case Test Suite for ex4 (Uninitialized Variables Analysis)
#
# Prerequisites:
#   Run on nova and build ANALYZER first:
#     cd ~/Compilation-03683133/ex4
#     make
#
# Usage (from the ex4/ directory):
#   bash tools/test_edge_cases.sh
# ==============================================================================

if [ ! -f "./ANALYZER" ]; then
    echo "Error: ./ANALYZER not found. Run 'make' inside ex4/ first."
    exit 1
fi

TMPDIR=$(mktemp -d /tmp/ex4_edge_XXXXXX)
trap 'rm -rf "$TMPDIR"' EXIT

PASS=0
FAIL=0

run_test() {
    local name="$1"
    local expected="$2"
    local code="$3"

    printf "%s\n" "$code" > "$TMPDIR/in.txt"
    java -jar ./ANALYZER "$TMPDIR/in.txt" "$TMPDIR/out.txt" > /dev/null 2>&1
    local rc=$?
    local got=""
    [ -f "$TMPDIR/out.txt" ] && got=$(cat "$TMPDIR/out.txt")

    if [ $rc -eq 0 ] && [ "$got" = "$expected" ]; then
        echo "PASS  $name"
        PASS=$((PASS + 1))
    else
        echo "FAIL  $name | got: '$got' (rc=$rc) | expected: '$expected'"
        FAIL=$((FAIL + 1))
    fi
}

# --- Figures 1-5 from ex4.pdf ---
run_test "Fig1_basic_uninit" $'g\ny' \
"int g;
void main() {
    int x;
    int y;
    int z;
    x := 1;
    if (y > 0) {
        z := x + g + 1;
        x := x + 1;
    }
}"

run_test "Fig2_propagation_through_temp" $'g\nx\ny' \
"int g;
void main() {
    int x := g * 2;
    int y;
    int z;
    g := 1;
    if (y > 0) {
        z := x + 1;
    }
}"

run_test "Fig3_while_conservative" $'g\nx\ny' \
"int g;
void main() {
    int x;
    int y;
    int z;
    while (y > 0) {
        z := x + 1;
        g := 1;
        y := y - 1;
    }
    PrintInt(g);
}"

run_test "Fig3_while_const_y_still_conservative" $'g\nx' \
"int g;
void main() {
    int x;
    int y := 10;
    int z;
    while (y > 0) {
        z := x + 1;
        g := 1;
        y := y - 1;
    }
    PrintInt(g);
}"

run_test "Fig4_shadowing_global_by_local" "x" \
"int x := 1;
void main() {
    int x;
    int y := x;
}"

run_test "Fig5_all_valid" "!OK" \
"int g0 := 0;
int g := g0 + 1;
void main() {
    int x := g * 2 + 3;
    int y := 10;
    int z;
    int w;
    while (y > 0) {
        z := x + 1 + y;
        g := 1;
        y := y - 1;
    }
    PrintInt(g);
}"

# --- Global execution order & missing main / globals ---
run_test "Global_after_main_initialized" "!OK" \
"int a := 1;
void main() {
    int x := a;
    PrintInt(x);
}
int b := a + 2;"

run_test "Main_can_use_global_declared_after_main" "!OK" \
"void main() {
    PrintInt(a);
}
int a := 1;"

run_test "Forward_global_initializer_is_semantic_error" "ERROR(1)" \
"int a := b;
int b := 1;"

run_test "Global_after_main_uninit_used_in_global" "u" \
"int u;
void main() {
    int x := 1;
    PrintInt(x);
}
int b := u + 1;"

run_test "No_main_valid_globals" "!OK" \
"int a := 5;
int b := a * 2;"

run_test "No_main_uninit_global" "a" \
"int a;
int b := a + 1;"

run_test "No_globals_main_only" "!OK" \
"void main() {
    int x := 42;
    PrintInt(x);
}"

# --- Taint / overwrite initialized with uninitialized ---
run_test "Overwrite_init_with_uninit" $'u\nx' \
"void main() {
    int x := 5;
    int u;
    x := u;
    PrintInt(x);
}"

# --- If / Else join semantics ---
run_test "IfElse_both_branches_init" "!OK" \
"void main() {
    int c := 1;
    int x;
    if (c > 0) {
        x := 10;
    } else {
        x := 20;
    }
    PrintInt(x);
}"

run_test "IfElse_only_then_init" "x" \
"void main() {
    int c := 1;
    int x;
    if (c > 0) {
        x := 10;
    } else {
        int dummy := 1;
    }
    PrintInt(x);
}"

# --- Nested block shadowing ---
run_test "Nested_block_shadowing_inner_uninit" "x" \
"void main() {
    int x := 1;
    if (x > 0) {
        int x;
        PrintInt(x);
    }
}"

run_test "Nested_block_shadowing_outer_still_init" "!OK" \
"void main() {
    int x := 1;
    if (x > 0) {
        int x;
    }
    PrintInt(x);
}"

# --- Loop back-edge propagation (uninit on 2nd iteration) ---
run_test "While_backedge_taint" $'u\nx' \
"void main() {
    int c := 1;
    int x := 1;
    int u;
    while (c > 0) {
        PrintInt(x);
        x := u;
    }
}"

# --- Dead code after return ---
run_test "Unreachable_after_return" "!OK" \
"void main() {
    int u;
    return;
    PrintInt(u);
}"

# --- Ex3 error passthrough (lexical / syntax / semantic) ---
run_test "Error_lexical" "ERROR" \
"void main() { int x := 007; }"

run_test "Error_syntax" "ERROR(1)" \
"void main() { int x := ; }"

run_test "Error_semantic" "ERROR(2)" \
"void main() {
    int x := y;
}"

echo "-----------------------------------"
echo "Passed: $PASS | Failed: $FAIL"
[ $FAIL -eq 0 ]