package org.swrltab.ui;

import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.swrlapi.factory.SWRLAPIFactory;

import java.nio.file.Files;
import java.util.Optional;

/** Runs with the application's manifest class path, without Maven's dependency class path. */
public class PackagedApplicationProbe
{
  public static void main(String[] args) throws Exception
  {
    Class.forName(SWRLTab.class.getName());
    Class.forName(SQWRLTab.class.getName());
    var manager = OWLManager.createOWLOntologyManager();
    var ontology = manager.createOntology(IRI.create("urn:standalone:test"));
    var format = new org.semanticweb.owlapi.formats.RDFXMLDocumentFormat();
    format.setDefaultPrefix("urn:standalone:test#");
    manager.setOntologyFormat(ontology, format);
    var df = manager.getOWLDataFactory();
    var person = df.getOWLClass(IRI.create("urn:standalone:test#Person"));
    var adult = df.getOWLClass(IRI.create("urn:standalone:test#Adult"));
    var alice = df.getOWLNamedIndividual(IRI.create("urn:standalone:test#alice"));
    manager.addAxiom(ontology, df.getOWLDeclarationAxiom(adult));
    manager.addAxiom(ontology, df.getOWLClassAssertionAxiom(person, alice));
    var rules = SWRLAPIFactory.createFileBackedSWRLRuleEngineModel(
      SWRLAPIFactory.createSWRLRuleEngine(ontology), Optional.empty());
    rules.getSWRLRuleEngine().createSWRLRule("adult", "Person(?p) -> Adult(?p)");
    require(!ontology.containsAxiom(df.getOWLClassAssertionAxiom(adult, alice)), "Premature inference");
    rules.getSWRLRuleEngine().infer();
    require(ontology.containsAxiom(df.getOWLClassAssertionAxiom(adult, alice)), "Missing rule inference");
    var queries = SWRLAPIFactory.createFileBackedSQWRLQueryEngineModel(
      SWRLAPIFactory.createSQWRLQueryEngine(ontology), Optional.empty());
    queries.getSQWRLQueryEngine().createSQWRLQuery("sum", "swrlb:add(?sum, 2, 3) -> sqwrl:select(?sum)");
    var file = Files.createTempFile("standalone-query-", ".owl").toFile();
    try {
      queries.saveAs(file);
      queries.close();
      require(!queries.hasBackingFile(), "Close retained backing file");
      require(queries.getSQWRLQueryEngine().getSQWRLQueries().isEmpty(), "Close retained old queries");
      queries.open(file);
      var result = queries.getSQWRLQueryEngine().runSQWRLQuery("sum");
      require(result.getNumberOfRows() == 1 && result.next(), "Wrong result count");
      require(result.getLiteral(0).getInteger().intValueExact() == 5 && !result.next(), "Wrong arithmetic result");
      queries.getSQWRLQueryEngine().deleteSWRLRule("sum");
      queries.getSQWRLQueryEngine().createSQWRLQuery("sum", "swrlb:add(?sum, 4, 3) -> sqwrl:select(?sum)");
      queries.save();
      queries.close();
      queries.open(file);
      result = queries.getSQWRLQueryEngine().runSQWRLQuery("sum");
      require(result.getNumberOfRows() == 1 && result.next() && result.getLiteral(0).getInteger().intValueExact() == 7,
        "Edited query did not survive save/reopen");
      System.out.println("PACKAGED APPLICATION PASS");
    } finally {
      Files.deleteIfExists(file.toPath());
    }
  }

  private static void require(boolean condition, String message)
  {
    if (!condition) throw new AssertionError(message);
  }
}
