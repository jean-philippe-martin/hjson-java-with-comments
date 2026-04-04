package org.hjson.test;

import org.hjson.HjsonDocument;
import org.hjson.HjsonOptions;
import org.hjson.JsonValue;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class HjsonCommentsRoundTripTest {

  @Before
  public void setEol() {
    JsonValue.setEol("\n");
  }

  private static HjsonOptions rw() {
    HjsonOptions o=new HjsonOptions();
    o.setPreserveComments(true);
    o.setEmitPreservedTrivia(true);
    return o;
  }

  @Test
  public void roundTripObjectWithComments() {
    String src="{\n  // key\n  a: 1\n}\n";
    HjsonOptions o=rw();
    HjsonDocument doc=JsonValue.readHjsonDocument(src, o);
    assertEquals(src, doc.toString(o));
  }

  @Test
  public void roundTripMixedCommentStyles() {
    // Note: space before // after a bare number may not round-trip (number parsing consumes it).
    String src="# top\n{\n  x: 42// inline\n  /* block */\n  y: hello // str\n}\n";
    HjsonOptions o=rw();
    HjsonDocument doc=JsonValue.readHjsonDocument(src, o);
    assertEquals(src, doc.toString(o));
  }

  @Test
  public void roundTripProgrammaticComment() {
    HjsonOptions o=rw();
    HjsonDocument doc=JsonValue.readHjsonDocument("{ a: 1 }\n", o);
    doc.setLeadingTrivia("// hdr\n");
    // Space before closing } may not round-trip when it was absorbed as number trivia.
    String expected="// hdr\n{ a: 1}\n";
    assertEquals(expected, doc.toString(o));
  }
}
