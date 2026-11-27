# Standalone SWRLTab

A Swing application for editing and running SWRL rules and SQWRL queries outside
Protégé. The `protege-6` branch uses **SWRLAPI 2.1.5-SNAPSHOT / OWLAPI 5.5.1**,
compiles to Java 11 bytecode and is validated on **JDK 17 / Maven 3.9**.

## Build and run

Clone the core sibling repositories from the build guide plus `swrltab`, all on
`protege-6`. From their workspace root:

```sh
mvn -B -f swrlapi-project/pom.xml -Pcore,standalone,nullness,static-analysis clean verify
```

No Protégé installation is required. Unzip
`target/swrltab-2.1.5-SNAPSHOT-application.zip` from this repository and change into
its application directory. Keep the main jar and `lib/` directory together:

```sh
# Rules; an ontology filename may be supplied as a final argument.
java -jar swrltab-2.1.5-SNAPSHOT.jar

# Queries; use ';' instead of ':' on Windows.
java -cp "swrltab-2.1.5-SNAPSHOT.jar:lib/*" org.swrltab.ui.SQWRLTab
```

`verify` exercises the assembled application in a separate Java process, including
rule inference, arithmetic queries, editing, saving, closing and reopening files.
The distribution uses ordinary OWLAPI dependencies rather than the host's OSGi
bundle. The [Protégé SWRLTab plugin](https://github.com/protegeproject/swrltab-plugin/tree/protege-6)
is a separate application with its own host and contributor-loading requirements.

[Build guide](https://github.com/protegeproject/swrlapi-project/blob/protege-6/README.md) · [Runbook](https://github.com/protegeproject/swrlapi-project/blob/protege-6/ops/runbook.md) · [Roadmap](https://github.com/protegeproject/swrlapi-project/blob/protege-6/ops/roadmap.md)

## License

[BSD 2-Clause](license.txt), copyright Stanford University.
