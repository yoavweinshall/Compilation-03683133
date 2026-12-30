#!/usr/bin/env python3
"""Large local regression suite for the Exercise 4 analyzer."""

from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
import subprocess
import tempfile


ROOT = Path(__file__).resolve().parents[1]
ANALYZER = ROOT / "ANALYZER"
TESTS = []


def expected(*names):
    return "\n".join(sorted(set(names))) if names else "!OK"


def add(name, source, answer):
    TESTS.append((name, source, answer))


def main(body, globals_=""):
    prefix = f"{globals_.rstrip()}\n" if globals_.strip() else ""
    return f"{prefix}void main() {{\n{body}\n}}\n"


# Single reads, unused declarations, initialized values, and assignment chains.
add("uninitialized_read", main("    int x;\n    PrintInt(x);"), expected("x"))
add("unused_uninitialized", main("    int x;"), expected())
add("initialized_constant", main("    int x := 7;\n    PrintInt(x);"), expected())
add(
    "expression_initializer_initialized",
    main("    int a := 2;\n    int b := a + 3;\n    PrintInt(b);"),
    expected(),
)

for depth in range(1, 16):
    names = [f"v{i}" for i in range(depth + 1)]
    declarations = "\n".join(f"    int {name};" for name in names)
    copies = "\n".join(f"    {names[i]} := {names[i - 1]};" for i in range(1, len(names)))
    body = f"{declarations}\n{copies}\n    PrintInt({names[-1]});"
    add(f"tainted_chain_depth_{depth}", main(body), expected(*names))

    seeded = declarations.replace("int v0;", "int v0 := 9;")
    add(f"initialized_chain_depth_{depth}", main(f"{seeded}\n{copies}\n    PrintInt({names[-1]});"), expected())

    no_final_read = f"{declarations}\n{copies}"
    add(
        f"tainted_chain_without_last_read_depth_{depth}",
        main(no_final_read),
        expected(*names[:-1]),
    )

# Taint propagation through every supported binary operator and operand side.
for operator in ("+", "-", "*", "/", "<", ">", "=", "and", "or"):
    for side in ("left", "right"):
        left, right = ("u", "i") if side == "left" else ("i", "u")
        body = (
            "    int u;\n"
            "    int i := 2;\n"
            "    int d;\n"
            f"    d := {left} {operator} {right};\n"
            "    PrintInt(d);"
        )
        add(f"operator_{operator}_{side}", main(body), expected("d", "u"))
        body_without_read = body.rsplit("\n", 1)[0]
        add(f"operator_{operator}_{side}_unused_result", main(body_without_read), expected("u"))

for expression in (
    "(u + 1) * (v - 2)",
    "u + (v * 3)",
    "(u + v) / 2",
    "(u < 2) and (v > 3)",
    "(u = 1) or (v = 2)",
):
    body = (
        "    int u;\n"
        "    int v;\n"
        "    int d;\n"
        f"    d := {expression};\n"
        "    PrintInt(d);"
    )
    add(f"nested_expression_{len(TESTS)}", main(body), expected("d", "u", "v"))

# Assignment overwrites, tainted values, and independent variables.
add(
    "tainted_assignment_not_later_read",
    main("    int u;\n    int x;\n    x := u;"),
    expected("u"),
)
add(
    "tainted_assignment_then_overwritten",
    main("    int u;\n    int x;\n    x := u;\n    x := 5;\n    PrintInt(x);"),
    expected("u"),
)
add(
    "initialized_value_overwritten_by_uninitialized",
    main("    int u;\n    int x := 5;\n    x := u;\n    PrintInt(x);"),
    expected("u", "x"),
)
add(
    "all_sources_reported_sorted_once",
    main("    int z;\n    int a;\n    int x;\n    x := z + a;\n    PrintInt(x);\n    PrintInt(z);"),
    expected("a", "x", "z"),
)

# If/else joins, including assignments that carry uninitialized values.
add(
    "if_without_else_may_skip_assignment",
    main("    int c := 1;\n    int x;\n    if (c > 0) { x := 1; }\n    PrintInt(x);"),
    expected("x"),
)
add(
    "if_else_both_initialize",
    main("    int c := 1;\n    int x;\n    if (c > 0) { x := 1; } else { x := 2; }\n    PrintInt(x);"),
    expected(),
)
add(
    "if_else_one_branch_uninitialized_source",
    main("    int c := 1;\n    int u;\n    int x;\n    if (c > 0) { x := u; } else { x := 2; }\n    PrintInt(x);"),
    expected("u", "x"),
)
add(
    "if_condition_uninitialized_only",
    main("    int c;\n    int x := 1;\n    if (c > 0) { x := 2; }\n    PrintInt(x);"),
    expected("c"),
)
add(
    "if_condition_and_join_uninitialized",
    main("    int c;\n    int x;\n    if (c > 0) { x := 2; }\n    PrintInt(x);"),
    expected("c", "x"),
)

for index in range(1, 13):
    names = [f"x{i}" for i in range(index)]
    declarations = "\n".join(f"    int {name};" for name in names)
    assigns_then = "\n".join(f"    {name} := {i + 1};" for i, name in enumerate(names))
    assigns_else = "\n".join(f"    {name} := {i + 20};" for i, name in enumerate(names))
    body = (
        f"    int c := {index};\n{declarations}\n"
        f"    if (c > 0) {{\n{assigns_then}\n    }} else {{\n{assigns_else}\n    }}\n"
        f"    PrintInt({names[-1]});"
    )
    add(f"if_else_all_vars_initialized_{index}", main(body), expected())

    partial = "\n".join(f"    {name} := 1;" for name in names[: index // 2])
    if not partial:
        partial = "    int unused := 1;"
    body = (
        f"    int c := {index};\n{declarations}\n"
        f"    if (c > 0) {{\n{partial}\n    }}\n"
        + "\n".join(f"    PrintInt({name});" for name in names)
    )
    add(f"if_without_else_partial_initialization_{index}", main(body), expected(*names))

# Loops: zero iterations, loop-carried taint, conditions, and nested control flow.
add(
    "while_condition_uninitialized",
    main("    int c;\n    int x := 1;\n    while (c > 0) { x := 2; }\n    PrintInt(x);"),
    expected("c"),
)
add(
    "while_may_not_initialize_after_loop",
    main("    int c := 1;\n    int x;\n    while (c > 0) { x := 2; }\n    PrintInt(x);"),
    expected("x"),
)
add(
    "while_loop_carried_taint",
    main("    int c := 1;\n    int u;\n    int x := 1;\n    while (c > 0) { PrintInt(x); x := u; }"),
    expected("u", "x"),
)
add(
    "while_body_uninitialized_use",
    main("    int c := 1;\n    int x;\n    while (c > 0) { PrintInt(x); }"),
    expected("x"),
)
add(
    "while_constant_true_still_may_skip",
    main("    int x;\n    while (1 > 0) { x := 1; }\n    PrintInt(x);"),
    expected("x"),
)
add(
    "nested_loops_uninitialized_conditions",
    main("    int a;\n    int b;\n    while (a > 0) { while (b > 0) { b := 1; } a := 1; }"),
    expected("a", "b"),
)

for depth in range(1, 11):
    variables = [f"v{i}" for i in range(depth)]
    declarations = "\n".join(f"    int {name};" for name in variables)
    body = (
        f"    int c := 1;\n{declarations}\n"
        f"    while (c > 0) {{\n"
        + "\n".join(f"        {name} := {i + 1};" for i, name in enumerate(variables))
        + "\n        c := 0;\n    }\n"
        + "\n".join(f"    PrintInt({name});" for name in variables)
    )
    add(f"loop_initializes_many_but_zero_iteration_{depth}", main(body), expected(*variables))

# Lexical scope and shadowing. Reports use source names, while dataflow distinguishes
# variable instances by the IR identity assigned to each declaration.
add(
    "inner_shadow_uninitialized_outer_initialized",
    main("    int x := 1;\n    if (x > 0) { int x; PrintInt(x); }\n    PrintInt(x);"),
    expected("x"),
)
add(
    "inner_shadow_initialized_outer_uninitialized",
    main("    int x;\n    if (1 > 0) { int x := 2; PrintInt(x); }\n    PrintInt(x);"),
    expected("x"),
)
add(
    "shadow_initializer_reads_outer_instance",
    main("    int x := 1;\n    if (x > 0) { int x := x; PrintInt(x); }\n    PrintInt(x);"),
    expected(),
)
add(
    "shadow_initializer_reads_uninitialized_outer",
    main("    int x;\n    if (1 > 0) { int x := x; PrintInt(x); }"),
    expected("x"),
)
add(
    "same_source_name_deduplicated",
    main("    int x;\n    PrintInt(x);\n    if (1 > 0) { int x; PrintInt(x); }"),
    expected("x"),
)

for depth in range(1, 9):
    nested = ["    int x := 1;"]
    for level in range(depth):
        nested.append("    if (1 > 0) {")
        nested.append("        int x;")
        nested.append("        PrintInt(x);")
        nested.append("    }")
    nested.append("    PrintInt(x);")
    add(f"nested_shadowing_depth_{depth}", main("\n".join(nested)), expected("x"))

# Globals: source-order initialization, later declarations, and global/local identity.
add("later_global_used_from_main", main("    PrintInt(g);", "int g := 4;"), expected())
# main cannot use a global declared after it: same semantic error as in Exercise 3.
add(
    "global_after_main_used_from_main",
    "void main() {\n    PrintInt(g);\n}\nint g := 4;\n",
    "ERROR(2)",
)
add(
    "uninitialized_global_read_from_main",
    main("    PrintInt(g);", "int g;"),
    expected("g"),
)
add(
    "uninitialized_global_initializer_source",
    main("    PrintInt(b);", "int a;\nint b := a + 1;"),
    expected("a", "b"),
)
add(
    "initialized_global_initializer_chain",
    main("    PrintInt(c);", "int a := 1;\nint b := a + 1;\nint c := b + 1;"),
    expected(),
)
add(
    "global_initialized_after_main_still_before_execution",
    "int a;\nvoid main() {\n    a := 1;\n    PrintInt(a);\n}\nint b := a;\n",
    expected("a"),
)
add(
    "local_shadows_initialized_global",
    main("    int g;\n    PrintInt(g);", "int g := 4;"),
    expected("g"),
)
add(
    "local_initialized_does_not_initialize_global",
    main("    int g := 4;\n    if (1 > 0) { int g := 3; }\n    PrintInt(g);"),
    expected(),
)
add(
    "global_tainted_in_main",
    main("    int u;\n    g := u;\n    PrintInt(g);", "int g := 1;"),
    expected("g", "u"),
)
add(
    "global_taint_repaired_before_read",
    main("    int u;\n    g := u;\n    g := 8;\n    PrintInt(g);", "int g := 1;"),
    expected("u"),
)
add("no_main_uninitialized_global_unused", "int g;\n", expected())
add("no_main_uninitialized_global_propagated", "int g;\nint h := g + 1;\n", expected("g"))

for count in range(1, 13):
    globals_ = "\n".join(
        [f"int g0 := {count};"]
        + [f"int g{i} := g{i - 1} + 1;" for i in range(1, count)]
    )
    add(
        f"global_initializer_chain_{count}",
        main(f"    PrintInt(g{count - 1});", globals_),
        expected(),
    )

# Control-flow paths around assignments and reads.
for count in range(1, 11):
    names = [f"n{i}" for i in range(count)]
    declarations = "\n".join(f"    int {name};" for name in names)
    body = (
        f"    int c := {count};\n{declarations}\n"
        f"    if (c > 0) {{\n"
        + "\n".join(f"        {name} := {name};" for name in names)
        + "\n    }\n"
        + "\n".join(f"    PrintInt({name});" for name in names)
    )
    # Each self-assignment reads the currently uninitialized variable, and the
    # absent else path preserves that state.
    add(f"conditional_self_assignments_{count}", main(body), expected(*names))

# Multiple uses, order independence, and overwritten temporary results.
for count in range(1, 13):
    variables = [f"r{i:02}" for i in range(count)]
    declarations = "\n".join(f"    int {name};" for name in reversed(variables))
    reads = "\n".join(f"    PrintInt({name});" for name in variables)
    add(f"sorted_output_{count}", main(f"{declarations}\n{reads}"), expected(*variables))


# Return statements: they end the path, and code after them is unreachable.
add("return_makes_rest_unreachable", main("    int x;\n    return;\n    PrintInt(x);"), expected())
add("use_before_return_reported", main("    int x;\n    PrintInt(x);\n    return;"), expected("x"))
add(
    "return_in_then_leaves_only_else_path",
    main("    int x;\n    if (1 > 0) { return; } else { x := 1; }\n    PrintInt(x);"),
    expected(),
)
add(
    "return_in_else_leaves_only_then_path",
    main("    int x;\n    if (1 > 0) { x := 1; } else { return; }\n    PrintInt(x);"),
    expected(),
)
add(
    "return_in_then_without_else",
    main("    int x;\n    if (1 > 0) { x := 1; return; }\n    PrintInt(x);"),
    expected("x"),
)
add(
    "return_in_both_branches",
    main("    int x;\n    if (1 > 0) { return; } else { return; }\n    PrintInt(x);"),
    expected(),
)
add(
    "return_in_loop_keeps_zero_iteration_path",
    main("    int x;\n    while (1 > 0) { x := 1; return; }\n    PrintInt(x);"),
    expected("x"),
)
add(
    "return_cuts_loop_back_edge",
    main("    int u;\n    int x := 1;\n    while (1 > 0) { PrintInt(x); x := u; return; }"),
    expected("u"),
)
add(
    "unreachable_loop_after_return",
    main("    int x;\n    return;\n    while (x > 0) { PrintInt(x); }"),
    expected(),
)


def error(name, *lines, line=None):
    """Expect ERROR(line), or plain ERROR (a lexical error) when line is None."""
    add(name, "\n".join(lines) + "\n", "ERROR" if line is None else f"ERROR({line})")


# Lexical errors.
error("lexical_leading_zero", "void main() {", "int x := 007;", "}")
error("lexical_integer_too_large", "void main() {", "int x := 32768;", "}")
error("lexical_illegal_character", "void main() {", "int x := 1 $ 2;", "}")
error("lexical_unclosed_comment", "void main() { int x := 1; }", "/* abc")
error("lexical_illegal_character_in_comment", "void main() { int x := 1; } // a_b")
error("lexical_error_after_semantic_error", "void main() {", "int x := y;", "int z := 007;", "}")
add("largest_integer_is_legal", main("    int x := 32767;\n    PrintInt(x);"), expected())

# Syntax errors.
error("syntax_empty_main", "void main() {}", line=1)
error("syntax_missing_expression", "void main() {", "int x;", "x := ;", "}", line=3)
error("syntax_missing_semicolon", "void main() {", "int x := 1", "int y;", "}", line=3)
error("syntax_statement_in_global_scope", "int x;", "x := 1;", line=2)
error("syntax_error_before_lexical_error", "void main() {", "int := 3;", "int z := 007;", "}", line=2)
error("syntax_error_after_semantic_error", "void main() {", "int x := y;", "x := ;", "}", line=3)

# Semantic errors: the first one is reported, even if there are uninitialized uses.
error("semantic_undeclared_variable", "void main() {", "int x;", "PrintInt(x);", "x := q;", "}", line=4)
error("semantic_forward_global_initializer", "int a := b;", "int b := 1;", line=1)
error("semantic_self_initializer", "void main() {", "int x := x;", "}", line=2)
error("semantic_duplicate_local", "void main() {", "int x;", "int x;", "}", line=3)
error("semantic_duplicate_global", "int x;", "void main() {", "PrintInt(1);", "}", "int x;", line=5)
error("semantic_global_named_main", "void main() {", "PrintInt(1);", "}", "int main;", line=4)
error("semantic_out_of_scope", "void main() {", "if (1) {", "int x := 1;", "}", "x := 2;", "}", line=5)
error("semantic_error_in_unreachable_code", "void main() {", "return;", "PrintInt(q);", "}", line=3)
error("semantic_division_by_zero", "void main() {", "int x := 5 / 0;", "}", line=2)
error("semantic_return_value_from_void", "void main() {", "return 1;", "}", line=2)
error("semantic_wrong_type", "void main() {", 'int x := "abc";', "}", line=2)
error("semantic_print_int_without_argument", "void main() {", "PrintInt();", "}", line=2)
error(
    "semantic_first_error_wins_over_later_global",
    "void main() {",
    "int x := q;",
    "}",
    "int a := 1;",
    "int a := 2;",
    line=2,
)


def run_one(test):
    name, source, want = test
    with tempfile.TemporaryDirectory(prefix="ex4_local_test_") as tmp:
        input_path = Path(tmp) / "input.l"
        output_path = Path(tmp) / "output.txt"
        input_path.write_text(source)
        try:
            result = subprocess.run(
                ["java", "-jar", str(ANALYZER), str(input_path), str(output_path)],
                text=True,
                stdout=subprocess.DEVNULL,
                stderr=subprocess.PIPE,
                timeout=15,
                check=False,
            )
        except subprocess.TimeoutExpired:
            return name, "TIMEOUT", want
        got = output_path.read_text() if output_path.exists() else "<no output file>"
        if result.returncode != 0:
            got = f"EXIT {result.returncode}: {result.stderr.strip()} | {got}"
        return name, got, want


def main_runner():
    if not ANALYZER.is_file():
        raise SystemExit(f"Analyzer not found at {ANALYZER}. Build it with `make` in ex4/.")

    failures = []
    with ThreadPoolExecutor(max_workers=8) as pool:
        for result in pool.map(run_one, TESTS):
            name, got, want = result
            if got != want:
                failures.append(result)

    for name, got, want in failures:
        print(f"FAIL {name}\n  got:      {got!r}\n  expected: {want!r}")

    passed = len(TESTS) - len(failures)
    print(f"Tests: {len(TESTS)} | Passed: {passed} | Failed: {len(failures)}")
    return 1 if failures else 0


if __name__ == "__main__":
    raise SystemExit(main_runner())
