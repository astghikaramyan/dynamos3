package com.xyz.offer.sync.search.util;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Base64;
import java.util.zip.GZIPInputStream;

import org.springframework.stereotype.Component;

@Component
public class DecompressEDAUtil {

  public String decompressEDAMessage(String compressed) throws IOException {
    byte[] decoded = Base64.getDecoder().decode(compressed);
    BufferedReader reader = new BufferedReader(new InputStreamReader(
        new GZIPInputStream(new ByteArrayInputStream(decoded)), "UTF-8"));
    Throwable var4 = null;

    try {
      Writer writer = new StringWriter();
      Throwable var6 = null;

      try {
        char[] buffer = new char[8192];

        int length;
        while ((length = reader.read(buffer)) > 0) {
          writer.write(buffer, 0, length);
        }

        String var9 = writer.toString();
        return var9;
      } catch (Throwable var32) {
        var6 = var32;
        throw var32;
      } finally {
        if (writer != null) {
          if (var6 != null) {
            try {
              writer.close();
            } catch (Throwable var31) {
              var6.addSuppressed(var31);
            }
          } else {
            writer.close();
          }
        }

      }
    } catch (Throwable var34) {
      var4 = var34;
      throw var34;
    } finally {
      if (reader != null) {
        if (var4 != null) {
          try {
            reader.close();
          } catch (Throwable var30) {
            var4.addSuppressed(var30);
          }
        } else {
          reader.close();
        }
      }
    }
  }
}
