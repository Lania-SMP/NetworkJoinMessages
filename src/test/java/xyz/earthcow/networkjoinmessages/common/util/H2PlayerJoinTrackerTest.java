package xyz.earthcow.networkjoinmessages.common.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import xyz.earthcow.networkjoinmessages.common.storage.SqlStorage;
import xyz.earthcow.networkjoinmessages.common.storage.impl.H2Storage;

import java.io.File;
import java.nio.file.Files;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class H2PlayerJoinTrackerTest {

    private File tempDbFile;
    private SqlStorage tracker;

//    @BeforeEach
//    void setUp() throws Exception {
//        tempDbFile = Files.createTempFile("testdb", ".mv.db").toFile();
//        tracker = new H2Storage();
//    }
//
//    @AfterEach
//    void tearDown() {
//        if (tempDbFile.exists()) tempDbFile.delete();
//    }
//
//    @Test
//    void testNewUUIDHasNotJoined() {
//        UUID uuid = UUID.randomUUID();
//        assertFalse(tracker.hasPlayerJoined(uuid), "New UUID should not be marked as joined");
//    }
//
//    @Test
//    void testMarkAsJoined() {
//        UUID uuid = UUID.randomUUID();
//        assertFalse(tracker.hasPlayerJoined(uuid));
//        tracker.markPlayerAsJoined(uuid, "Player 1");
//        assertTrue(tracker.hasPlayerJoined(uuid), "UUID should be marked as joined after insert");
//    }
//
//    @Test
//    void testDoubleInsert() {
//        UUID uuid = UUID.randomUUID();
//        tracker.markPlayerAsJoined(uuid, "Player 2");
//        tracker.markPlayerAsJoined(uuid, "Player 2"); // Should not throw any exceptions
//        assertTrue(tracker.hasPlayerJoined(uuid));
//    }
//
//    @Test
//    void testMultipleUUIDs() {
//        UUID uuid1 = UUID.randomUUID();
//        UUID uuid2 = UUID.randomUUID();
//        tracker.markPlayerAsJoined(uuid1, "Player 3");
//        assertTrue(tracker.hasPlayerJoined(uuid1));
//        assertFalse(tracker.hasPlayerJoined(uuid2));
//    }
}
