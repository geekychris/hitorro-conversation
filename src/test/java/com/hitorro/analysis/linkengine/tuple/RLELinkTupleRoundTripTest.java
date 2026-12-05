package com.hitorro.analysis.linkengine.tuple;

import com.hitorro.util.io.largedata.compressedstreams.COutputStream;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class RLELinkTupleRoundTripTest {

    private static class MemStream extends COutputStream {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        @Override
        protected void flushBuffer(byte[] b, int len) {
            bytes.write(b, 0, len);
        }

        @Override
        public long length() {
            return bytes.size();
        }
    }

    private static RLEByteArrayTupleLinkReader reader(MemStream os) throws IOException {
        os.flush();
        RLEByteArrayTupleLinkReader r = new RLEByteArrayTupleLinkReader();
        r.set(os.bytes.toByteArray(), 0);
        return r;
    }

    @Test
    void emptyStreamYieldsNothing() throws IOException {
        MemStream os = new MemStream();
        RLELinkTupleWriter w = new RLELinkTupleWriter();
        w.setOutputStream(os);
        w.close();
        assertFalse(reader(os).readNext());
    }

    @Test
    void ascendingDocIdsRoundTripWithMetricAndMultipleTuplesPerDoc() throws IOException {
        MemStream os = new MemStream();
        RLELinkTupleWriter w = new RLELinkTupleWriter();
        w.setOutputStream(os);
        w.writeTuple(5, LinkTupleReader.TypeHRef, (byte) 0, (short) 100);
        w.writeTuple(300, LinkTupleReader.TypeTextualSimilarity, (byte) 42, (short) 200);
        // two more tuples for the same doc id
        w.writeTuple(300, LinkTupleReader.TypeComment, (byte) 0, (short) 200);
        w.writeTuple(300, LinkTupleReader.TypeTextualSimilarity, (byte) 7, (short) 200);
        w.writeTuple(100000, LinkTupleReader.TypeRssShare, (byte) 0, (short) 300);
        w.close();

        RLEByteArrayTupleLinkReader r = reader(os);

        assertTrue(r.readNext());
        assertEquals(5, r.readerDocumentId);
        assertEquals(LinkTupleReader.TypeHRef, r.m_typeCode);
        assertEquals(100, r.m_date);

        assertTrue(r.readNext());
        assertEquals(300, r.readerDocumentId);
        assertEquals(LinkTupleReader.TypeTextualSimilarity, r.m_typeCode);
        assertEquals(200, r.m_date);
        assertEquals(42, r.getMetric());

        assertTrue(r.readNext());
        assertEquals(300, r.readerDocumentId);
        assertEquals(LinkTupleReader.TypeComment, r.m_typeCode);

        assertTrue(r.readNext());
        assertEquals(300, r.readerDocumentId);
        assertEquals(LinkTupleReader.TypeTextualSimilarity, r.m_typeCode);
        assertEquals(7, r.getMetric());

        assertTrue(r.readNext());
        assertEquals(100000, r.readerDocumentId);
        assertEquals(LinkTupleReader.TypeRssShare, r.m_typeCode);
        assertEquals(300, r.m_date);

        assertFalse(r.readNext());
    }
}
