SWRLTab
=======

[![Build Status](https://travis-ci.org/protegeproject/swrltab.svg?branch=master)](https://travis-ci.org/protegeproject/swrltab)

The SWRLTab is a [SWRLAPI](https://github.com/protegeproject/swrlapi/wiki)-based environment that provides a set of standalone graphical interfaces for managing SWRL rules and SQWRL queries. 

Documentation can be found at the [SWRLTab Wiki](https://github.com/protegeproject/swrltab/wiki).

A [Protégé Desktop Ontology Editor](http://protege.stanford.edu)-based [SWRLTab Plugin](https://github.com/protegeproject/swrltab-plugin/wiki) is also available.

### Building and Running

This branch targets SWRLAPI 2.1.5-SNAPSHOT and OWLAPI 5.5.1, with Java 11
bytecode; the supported validation build uses JDK 17 and Maven 3.9.
Keep `swrlapi-parent`, `swrlapi`, `swrlapi-drools-engine`, `swrltab`, and
`swrlapi-project` as sibling checkouts, then run from their workspace directory:

```sh
mvn -f swrlapi-project/pom.xml -Pcore,standalone,static-analysis clean verify
```

Unzip `swrltab/target/swrltab-2.1.5-SNAPSHOT-application.zip` and change into
its application directory. The main jar and its `lib/` directory must stay together;
the manifest supplies the dependency class path without merging service files.

```sh
# Rules interface; the ontology filename is optional.
java -jar swrltab-2.1.5-SNAPSHOT.jar [ontology.owl]

# Queries interface; use ';' instead of ':' in the class path on Windows.
java -cp "swrltab-2.1.5-SNAPSHOT.jar:lib/*" org.swrltab.ui.SQWRLTab [ontology.owl]
```

`verify` tests the assembled application's class path in a separate Java process,
including inference, SQWRL arithmetic, editing, saving, closing, and reopening files.
The distribution uses ordinary OWLAPI dependency jars, without the OSGi distribution's
embedded libraries or the obsolete Checker compiler/JDK 8 artifacts.

#### License

The software is licensed under the [BSD 2-clause License](https://github.com/protegeproject/swrltab/blob/master/license.txt).

#### Questions

If you have questions about this library, please go to the main
Protégé website and subscribe to the [Protégé Developer Support
mailing list](http://protege.stanford.edu/support.php#mailingListSupport).
After subscribing, send messages to protege-dev at lists.stanford.edu.
