/*******************************************************************************
 * Copyright (c) 2013, 2015 EclipseSource.
 * Copyright (c) 2015-2017 Christian Zangl
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 ******************************************************************************/
package org.hjson;

import java.io.IOException;
import java.io.Serializable;
import java.io.StringWriter;
import java.io.Writer;

/**
 * Root Hjson value together with leading and trailing trivia (whitespace and comments) from the
 * source when {@link HjsonOptions#getPreserveComments()} was enabled during parsing.
 */
public class HjsonDocument implements Serializable {

  private static final long serialVersionUID=1L;

  private JsonValue root;
  private String leadingTrivia;
  private String trailingTrivia;

  /**
   * Creates a document with no root trivia (equivalent to parsing without leading/trailing gaps).
   *
   * @param root
   *          the root value, must not be {@code null}
   */
  public HjsonDocument(JsonValue root) {
    if (root==null) {
      throw new NullPointerException("root is null");
    }
    this.root=root;
    this.leadingTrivia="";
    this.trailingTrivia="";
  }

  /**
   * Creates a document with explicit leading and trailing trivia.
   *
   * @param root
   *          the root value, must not be {@code null}
   * @param leadingTrivia
   *          text before the root value (never {@code null})
   * @param trailingTrivia
   *          text after the root value (never {@code null})
   */
  public HjsonDocument(JsonValue root, String leadingTrivia, String trailingTrivia) {
    if (root==null) {
      throw new NullPointerException("root is null");
    }
    this.root=root;
    this.leadingTrivia=leadingTrivia!=null ? leadingTrivia : "";
    this.trailingTrivia=trailingTrivia!=null ? trailingTrivia : "";
  }

  /**
   * Returns the root JSON value.
   *
   * @return the root value
   */
  public JsonValue getRoot() {
    return root;
  }

  /**
   * Sets the root value.
   *
   * @param root
   *          the new root, must not be {@code null}
   */
  public void setRoot(JsonValue root) {
    if (root==null) {
      throw new NullPointerException("root is null");
    }
    this.root=root;
  }

  /**
   * Returns trivia before the root value (whitespace and comments as in the source).
   *
   * @return leading trivia, never {@code null}
   */
  public String getLeadingTrivia() {
    return leadingTrivia;
  }

  /**
   * Sets leading trivia before the root value.
   *
   * @param leadingTrivia
   *          trivia text, or {@code null} to clear
   */
  public void setLeadingTrivia(String leadingTrivia) {
    this.leadingTrivia=leadingTrivia!=null ? leadingTrivia : "";
  }

  /**
   * Returns trivia after the root value (whitespace and comments as in the source).
   *
   * @return trailing trivia, never {@code null}
   */
  public String getTrailingTrivia() {
    return trailingTrivia;
  }

  /**
   * Sets trailing trivia after the root value.
   *
   * @param trailingTrivia
   *          trivia text, or {@code null} to clear
   */
  public void setTrailingTrivia(String trailingTrivia) {
    this.trailingTrivia=trailingTrivia!=null ? trailingTrivia : "";
  }

  /**
   * Writes this document as Hjson using the given options.
   *
   * @param writer
   *          the writer
   * @param options
   *          Hjson options (must not be {@code null})
   * @throws IOException
   *           if an I/O error occurs
   */
  public void writeTo(Writer writer, HjsonOptions options) throws IOException {
    if (options==null) {
      throw new NullPointerException("options is null");
    }
    WritingBuffer buffer=new WritingBuffer(writer, 128);
    new HjsonWriter(options).saveDocument(this, buffer, 0, "", true);
    buffer.flush();
  }

  /**
   * Returns the Hjson string for this document.
   *
   * @param options
   *          Hjson options (must not be {@code null})
   * @return the serialized Hjson
   */
  public String toString(HjsonOptions options) {
    StringWriter sw=new StringWriter();
    try {
      writeTo(sw, options);
    } catch(IOException ex) {
      throw new RuntimeException(ex);
    }
    return sw.toString();
  }

  /**
   * Two documents are equal if their root values are JSON-equal and leading/trailing trivia match.
   *
   * @param object
   *          other object
   * @return true if equal
   */
  @Override
  public boolean equals(Object object) {
    if (this==object) {
      return true;
    }
    if (object==null || getClass()!=object.getClass()) {
      return false;
    }
    HjsonDocument other=(HjsonDocument)object;
    return root.equals(other.root)
        && leadingTrivia.equals(other.leadingTrivia)
        && trailingTrivia.equals(other.trailingTrivia);
  }

  @Override
  public int hashCode() {
    int result=root.hashCode();
    result=31 * result+leadingTrivia.hashCode();
    result=31 * result+trailingTrivia.hashCode();
    return result;
  }
}
