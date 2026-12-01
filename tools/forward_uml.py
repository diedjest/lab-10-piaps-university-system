"""Generate Java class skeletons from the project's PlantUML class model."""

import re
import sys
from pathlib import Path


PACKAGE = "ru.vsu.cs.uvarovdp.university"
IMPORTS = {
    "LocalDate": "java.time.LocalDate",
    "List": "java.util.List",
    "Map": "java.util.Map",
    "Set": "java.util.Set",
    "Scanner": "java.util.Scanner",
    "PrintStream": "java.io.PrintStream",
}
VISIBILITY = {"+": "public ", "-": "private ", "#": "protected ", "~": ""}


def parameter_pairs(parameters):
    return [tuple(parameter.split(": ", 1)) for parameter in re.split(r", (?=\w+: )", parameters) if parameter]


def java_member(line, parent_constructor):
    visibility = VISIBILITY[line[0]]
    declaration = line[1:].strip()
    modifier = ""
    if declaration.startswith("{static} "):
        modifier = "static "
        declaration = declaration.removeprefix("{static} ")
    if "(" not in declaration:
        name, kind = declaration.split(": ", 1)
        return f"    {visibility}{modifier}{kind} {name};"
    name, tail = declaration.split("(", 1)
    parameters, result = tail.split(")", 1)
    args = ", ".join(f"{kind} {parameter}" for parameter, kind in parameter_pairs(parameters))
    if result:
        signature = f"{result.removeprefix(': ')} {name}({args})"
    else:
        signature = f"{name}({args})"
    super_call = ""
    if parent_constructor is not None and not result:
        inherited = ", ".join(parameter for parameter, _ in parameter_pairs(parent_constructor))
        super_call = f"        super({inherited});\n"
    return (
        f"    {visibility}{modifier}{signature} {{\n"
        f"{super_call}        throw new UnsupportedOperationException(\"Implement {name}\");\n"
        "    }"
    )


def main():
    model = Path(sys.argv[1]).read_text(encoding="utf-8")
    output = Path(sys.argv[2]).joinpath(*PACKAGE.split("."))
    output.mkdir(parents=True, exist_ok=True)
    parents = {
        child: parent
        for parent, child in re.findall(r"^(\w+) <\|-- (\w+)$", model, re.MULTILINE)
    }
    classes = re.findall(r"^(abstract class|class) (\w+) \{\n(.*?)^\}", model, re.MULTILINE | re.DOTALL)
    if not classes:
        raise SystemExit("No class definitions found")
    class_bodies = {name: body for _, name, body in classes}
    for kind, name, body in classes:
        parent = parents.get(name)
        parent_constructor = None
        if parent:
            parent_constructor = re.search(rf"^\s*[+#~-] {parent}\(([^)]*)\)$", class_bodies[parent], re.MULTILINE)[1]
        imports = [
            f"import {path};" for key, path in IMPORTS.items() if re.search(rf"\b{key}\b", body)
        ]
        members = [java_member(line.strip(), parent_constructor) for line in body.splitlines() if line.strip()]
        header = [f"package {PACKAGE};", "", *imports, ""] if imports else [f"package {PACKAGE};", ""]
        superclass = f" extends {parent}" if parent else ""
        source = [*header, f"public {kind} {name}{superclass} {{", "\n\n".join(members), "}", ""]
        (output / f"{name}.java").write_text("\n".join(source), encoding="utf-8")
    print(f"Generated {len(classes)} Java class skeletons in {output}")


if __name__ == "__main__":
    main()
