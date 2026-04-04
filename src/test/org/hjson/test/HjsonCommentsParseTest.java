package org.hjson.test;

import org.hjson.HjsonDocument;
import org.hjson.HjsonOptions;
import org.hjson.JsonArray;
import org.hjson.JsonObject;
import org.hjson.JsonValue;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class HjsonCommentsParseTest {

  private static HjsonOptions opts() {
    HjsonOptions o=new HjsonOptions();
    o.setPreserveComments(true);
    return o;
  }

  @Test
  public void hashCommentCapturedBeforeKey() {
    String src="# hello\na: 1\n";
    HjsonDocument doc=JsonValue.readHjsonDocument(src, opts());
    assertTrue(doc.getLeadingTrivia().contains("# hello"));
    JsonObject o=doc.getRoot().asObject();
    assertTrue(o.hasHjsonMemberTrivia());
    assertEquals("", o.getMemberLeadingBeforeName(0));
    String name=null;
    for (JsonObject.Member m : o) {
      name=m.getName();
      break;
    }
    assertEquals("a", name);
  }

  @Test
  public void slashSlashInlineAfterValue() {
    String src="{\n  x: 42 // tail\n}\n";
    HjsonDocument doc=JsonValue.readHjsonDocument(src, opts());
    JsonObject o=doc.getRoot().asObject();
    assertTrue(o.getMemberTriviaAfterValue(0).contains("// tail"));
  }

  @Test
  public void blockCommentMultiline() {
    String src="{\n  /* line1\n     line2 */\n  k: 1\n}\n";
    HjsonDocument doc=JsonValue.readHjsonDocument(src, opts());
    JsonObject o=doc.getRoot().asObject();
    String lbn=o.getMemberLeadingBeforeName(0);
    assertNotNull(lbn);
    assertTrue(lbn.contains("/*"));
    assertTrue(lbn.contains("*/"));
  }

  @Test
  public void arrayElementTrivia() {
    String src="[ #h\n  1 //a\n, 2 ]\n";
    HjsonDocument doc=JsonValue.readHjsonDocument(src, opts());
    JsonArray a=doc.getRoot().asArray();
    assertTrue(a.hasHjsonElementTrivia());
    assertTrue(a.getElementLeadingBefore(0).contains("#h"));
    assertTrue(a.getElementTriviaAfterValue(0).contains("//a"));
  }

  @Test
  public void emptyObjectBracesTrivia() {
    String src="{ /*x*/ }\n";
    HjsonDocument doc=JsonValue.readHjsonDocument(src, opts());
    JsonObject o=doc.getRoot().asObject();
    assertEquals(0, o.size());
    assertEquals(" /*x*/ ", o.getTriviaEmptyBraces());
  }

  @Test
  public void documentLeadingTrailing() {
    String src="  // top\n{}\n// end\n";
    HjsonDocument doc=JsonValue.readHjsonDocument(src, opts());
    assertTrue(doc.getLeadingTrivia().contains("// top"));
    assertTrue(doc.getTrailingTrivia().contains("// end"));
  }

  @Test
  public void betweenNameAndColonTrivia() {
    String src="{ \"k\"  /*c*/ : 1 }\n";
    HjsonDocument doc=JsonValue.readHjsonDocument(src, opts());
    JsonObject o=doc.getRoot().asObject();
    assertTrue(o.getMemberBetweenNameAndColon(0).contains("/*c*/"));
  }
}
