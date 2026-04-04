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

/**
 * Helpers to format Hjson comment text with the usual delimiters when building trivia programmatically.
 */
public final class HjsonComment {

  /**
   * Comment style in Hjson sources.
   */
  public enum Kind {
    /** {@code #} to end of line */
    HASH,
    /** {@code //} to end of line */
    LINE,
    /** {@code /* ... *\/} */
    BLOCK
  }

  private HjsonComment() {
  }

  /**
   * Formats a hash-style line comment: {@code #}{@code text}{@code \n}
   *
   * @param text
   *          comment body without {@code #} or newline
   * @return formatted trivia
   */
  public static String formatHash(String text) {
    return "#"+(text==null ? "" : text)+"\n";
  }

  /**
   * Formats a {@code //} line comment: {@code //}{@code text}{@code \n}
   *
   * @param text
   *          comment body without slashes or newline
   * @return formatted trivia
   */
  public static String formatLine(String text) {
    return "//"+(text==null ? "" : text)+"\n";
  }

  /**
   * Formats a block comment: {@code /*}{@code text}{@code *\/}
   *
   * @param text
   *          comment body (must not contain {@code *\/})
   * @return formatted trivia
   */
  public static String formatBlock(String text) {
    return "/*"+(text==null ? "" : text)+"*/";
  }

  /**
   * Formats a comment of the given kind. For {@link Kind#BLOCK}, the text must not contain
   * {@code *\/}.
   *
   * @param kind
   *          comment kind
   * @param text
   *          body text
   * @return formatted trivia
   */
  public static String format(Kind kind, String text) {
    switch (kind) {
      case HASH:
        return formatHash(text);
      case LINE:
        return formatLine(text);
      case BLOCK:
        return formatBlock(text);
      default:
        throw new IllegalArgumentException("kind");
    }
  }
}
