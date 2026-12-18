#!/bin/bash
# ==============================================================================
# Edge-Case Semantic Test Suite for ex3 (Tables 1-10 + Section 2 rules)
#
# Prerequisites:
#   Run on nova (or an environment with jflex/cup) and build SEMANT first:
#     cd ~/Compilation-03683133/ex3
#     make
#
# Usage (from the ex3/ directory):
#   bash tools/test_edge_cases.sh
#
# Notes:
#   - Creates an isolated temp directory under /tmp and cleans it up on exit.
#   - Exits with status 0 if all tests pass, 1 otherwise.
# ==============================================================================

if [ ! -f "./SEMANT" ]; then
    echo "Error: ./SEMANT not found. Run 'make' inside ex3/ first."
    exit 1
fi

TMPDIR=$(mktemp -d /tmp/ex3_edge_XXXXXX)
trap 'rm -rf "$TMPDIR"' EXIT

PASS=0
FAIL=0

run_test() {
    local name="$1"
    local expected="$2"
    local code="$3"

    printf "%s\n" "$code" > "$TMPDIR/in.txt"
    java -jar ./SEMANT "$TMPDIR/in.txt" "$TMPDIR/out.txt" > /dev/null 2>&1
    local rc=$?
    local got=""
    [ -f "$TMPDIR/out.txt" ] && got=$(cat "$TMPDIR/out.txt")

    if [ $rc -eq 0 ] && [ "$got" = "$expected" ]; then
        echo "PASS  $name ($got)"
        PASS=$((PASS + 1))
    else
        echo "FAIL  $name | got: '$got' (rc=$rc) | expected: '$expected'"
        FAIL=$((FAIL + 1))
    fi
}

# --- Table 1: Ordering & Inheritance ---
run_test "T1_1_extend_undefined" "ERROR(1)" \
"class Son extends Father { int bar; }
class Father { void foo() { PrintInt(8); } }"

run_test "T1_2_use_class_before_def" "ERROR(2)" \
"class Edge {
    Vertex u;
}
class Vertex { int weight; }"

run_test "T1_3_call_method_before_def" "ERROR(2)" \
"class UseBeforeDef {
    void foo() { bar(8); }
    void bar(int i) { PrintInt(i); }
}"

run_test "T1_4_use_field_before_def" "ERROR(2)" \
"class UseBeforeDef {
    void foo() { PrintInt(i); }
    int i;
}"

# --- Table 2: Overloading, Overriding, Shadowing ---
run_test "T2_1_override_wrong_ret" "ERROR(3)" \
"class Father { int foo() { return 83; } }
class Son extends Father {
    void foo() { PrintInt(8); }
}"

run_test "T2_2_override_valid" "OK" \
"class Father { int foo(int i) { return 8; } }
class Son extends Father {
    int foo(int j) { return j; }
}"

run_test "T2_3_overload_same_class" "ERROR(3)" \
"class IllegalSameName {
    void foo() { PrintInt(8); }
    void foo(int i) { PrintInt(i); }
}"

run_test "T2_4_override_subclass_param" "ERROR(3)" \
"class Father { int foo(Father f) { return 8; } }
class Son extends Father {
    int foo(Son s) { return 1; }
}"

run_test "T2_5_field_and_method_same_name" "ERROR(3)" \
"class IllegalSameName {
    int foo;
    void foo(int i) { PrintInt(i); }
}"

run_test "T2_6_shadow_super_field" "ERROR(3)" \
"class Father { int foo; }
class Son extends Father {
    string foo;
}"

run_test "T2_7_method_shadows_super_field" "ERROR(3)" \
"class Father { int foo; }
class Son extends Father {
    void foo() { return; }
}"

# --- Tables 3-6: Inheritance, Nil, Distinct Arrays ---
run_test "T3_subclass_arg" "OK" \
"class Father { int i; }
class Son extends Father { int j; }
void foo(Father f) { PrintInt(f.i); }
void main() { Son s; foo(s); }"

run_test "T4_nil_class_arg" "OK" \
"class Father { int i; }
void foo(Father f) { PrintInt(f.i); }
void main() { foo(nil); }"

run_test "T5_non_interchangeable_arrays" "ERROR(7)" \
"array gradesArray = int[];
array IDsArray = int[];
void F(IDsArray ids) { PrintInt(ids[6]); }
void main() {
    IDsArray ids := new int[8];
    gradesArray grades := new int[8];
    F(grades);
}"

run_test "T6_nil_array_arg" "OK" \
"array IntArray = int[];
void F(IntArray A) { PrintInt(A[8]); }
void main() { F(nil); }"

# --- Table 7: Assignments ---
run_test "T7_1_assign_nil_to_class" "OK" \
"class Father { int i; }
Father f := nil;"

run_test "T7_2_assign_son_to_father" "OK" \
"class Father { int i; }
class Son extends Father { int j; }
Father f := new Son;"

run_test "T7_3_assign_distinct_arrays" "ERROR(5)" \
"array gradesArray = int[];
array IDsArray = int[];
IDsArray i := new int[8];
gradesArray g := new int[8];
void foo() { i := g; }"

run_test "T7_4_assign_nil_to_string" "ERROR(1)" \
"string s := nil;"

run_test "T7_5_assign_nil_to_int" "ERROR(1)" \
"int x := nil;"

# --- Table 8: Equality Testing ---
run_test "T8_1_class_eq_nil" "OK" \
"class Father { int i; }
int Check(Father f) { if (f = nil) { return 800; } return 774; }"

run_test "T8_2_string_eq_literal" "OK" \
"int Check(string s) { return s = \"abc\"; }"

run_test "T8_3_distinct_arrays_eq" "ERROR(5)" \
"array gradesArray = int[];
array IDsArray = int[];
IDsArray i := new int[8];
gradesArray g := new int[8];
int j := i = g;"

run_test "T8_4_father_eq_son" "OK" \
"class Father { int i; }
class Son extends Father { int j; }
void main() { Father f; Son s; int b := f = s; int c := s = f; }"

run_test "T8_5_int_eq_nil" "ERROR(1)" \
"void main() { int x := 1; int b := x = nil; }"

# --- Table 9: Binary Operations ---
run_test "T9_1_div_by_zero_const" "ERROR(2)" \
"class Father {
    int foo() { return 8 / 0; }
}"

run_test "T9_2_string_concat" "OK" \
"class Father { string s1; string s2; }
void foo(Father f) { f.s1 := f.s1 + f.s2; }"

run_test "T9_3_string_lt" "ERROR(2)" \
"class Father { string s1; string s2; }
void foo(Father f) { int i := f.s1 < f.s2; }"

run_test "T9_4_int_plus_string" "ERROR(1)" \
"void main() { int x := 1 + \"a\"; }"

# --- Table 10: Scope Rules ---
run_test "T10_1_local_shadows_global" "OK" \
"int salary := 7800;
void foo() { string salary := \"six\"; }"

run_test "T10_2_param_shadows_global" "OK" \
"int salary := 7800;
void foo(string salary) { PrintString(salary); }"

run_test "T10_3_local_shadows_param" "ERROR(2)" \
"void foo(string salary) {
    int salary := 7800;
    PrintString(salary);
}"

run_test "T10_4_local_shadows_field" "OK" \
"string myvar := \"ab\";
class Father {
    Father myvar := nil;
    void foo() { int myvar := 100; PrintInt(myvar); }
}"

run_test "T10_5_method_shadows_global_func" "OK" \
"int foo(string s) { return 800; }
class Father {
    string foo(string s) { return s; }
    void Print() { PrintString(foo(\"Jerry\")); }
}"

# --- Extra Section 2 Checks ---
run_test "EX_new_array_zero_size" "ERROR(2)" \
"array A = int[];
void main() { A a := new int[0]; }"

run_test "EX_new_array_neg_size" "ERROR(2)" \
"array A = int[];
void main() { A a := new int[-3]; }"

run_test "EX_subscript_neg_const" "ERROR(2)" \
"array A = int[];
void main() { A a := new int[5]; int x := a[-1]; }"

run_test "EX_void_var" "ERROR(1)" \
"void x;"

run_test "EX_void_array" "ERROR(1)" \
"array A = void[];"

run_test "EX_void_return_with_val" "ERROR(2)" \
"void f() {
    return 1;
}"

run_test "EX_nonvoid_empty_return" "ERROR(2)" \
"int f() {
    return;
}"

run_test "EX_nonvoid_missing_return_ok" "OK" \
"int f(int x) {
    if (x = 7) { return 1; }
}"

run_test "EX_recursive_func" "OK" \
"int fact(int n) {
    if (n = 0) { return 1; }
    return n * fact(n - 1);
}"

run_test "EX_redefine_PrintInt" "ERROR(1)" \
"void PrintInt(int x) { return; }"

echo "-----------------------------------"
echo "Passed: $PASS | Failed: $FAIL"
[ $FAIL -eq 0 ]