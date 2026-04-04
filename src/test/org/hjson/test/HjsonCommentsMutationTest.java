package org.hjson.test;

import org.hjson.HjsonComment;
import org.hjson.HjsonDocument;
import org.hjson.HjsonOptions;
import org.hjson.JsonArray;
import org.hjson.JsonObject;
import org.hjson.JsonValue;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class HjsonCommentsMutationTest {

  @Test
  public void documentLeadingTrailingMutation() {
    HjsonDocument doc=new HjsonDocument(JsonValue.NULL);
    doc.setLeadingTrivia("// a\n");
    doc.setTrailingTrivia("\n// z\n");
    assertEquals("// a\n", doc.getLeadingTrivia());
    assertTrue(doc.getTrailingTrivia().contains("// z"));
  }

  @Test
  public void memberSettersViaIterator() {
    HjsonOptions opt=new HjsonOptions();
    opt.setPreserveComments(true);
    HjsonDocument doc=JsonValue.readHjsonDocument("{ a: 1 }\n", opt);
    JsonObject root=doc.getRoot().asObject();
    for (JsonObject.Member m : root) {
      m.setLeadingBeforeName(HjsonComment.formatLine("note"));
    }
    assertTrue(root.getMemberLeadingBeforeName(0).contains("//"));
  }

  @Test
  public void arrayElementMutation() {
    HjsonOptions opt=new HjsonOptions();
    opt.setPreserveComments(true);
    HjsonDocument doc=JsonValue.readHjsonDocument("[1]\n", opt);
    JsonArray a=doc.getRoot().asArray();
    a.setElementLeadingBefore(0, HjsonComment.formatHash("h"));
    assertTrue(a.getElementLeadingBefore(0).contains("#"));
  }
}
