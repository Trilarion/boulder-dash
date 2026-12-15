package boulderdash.client.viewmodel;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.AclEntry;
import java.nio.file.attribute.AclEntryPermission;
import java.nio.file.attribute.AclEntryType;
import java.nio.file.attribute.AclFileAttributeView;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Makes the files of a directory impossible to list until it is closed. Skips the test where this has no effect,
 * e.g. for the root user.
 */
final class UnreadableDirectory implements AutoCloseable {

    private interface Restore {
        void run() throws IOException;
    }

    private final Restore restore;

    UnreadableDirectory(Path directory) throws IOException {
        restore = deny(directory);
        if (canList(directory)) {
            close();
            assumeTrue(false, "the directory can still be listed");
        }
    }

    private static Restore deny(Path directory) throws IOException {
        PosixFileAttributeView posix = Files.getFileAttributeView(directory, PosixFileAttributeView.class);
        if (posix != null) {
            Set<PosixFilePermission> previous = posix.readAttributes().permissions();
            posix.setPermissions(PosixFilePermissions.fromString("-wx------"));
            return () -> posix.setPermissions(previous);
        }

        // Windows
        AclFileAttributeView view = Files.getFileAttributeView(directory, AclFileAttributeView.class);
        assumeTrue(view != null, "the file system has no permissions");
        List<AclEntry> previous = view.getAcl();
        List<AclEntry> denied = new ArrayList<>(previous);
        denied.addFirst(AclEntry.newBuilder()
                .setType(AclEntryType.DENY)
                .setPrincipal(directory.getFileSystem().getUserPrincipalLookupService()
                        .lookupPrincipalByName(System.getProperty("user.name")))
                .setPermissions(AclEntryPermission.LIST_DIRECTORY)
                .build());
        view.setAcl(denied);
        return () -> view.setAcl(previous);
    }

    private static boolean canList(Path directory) {
        try (DirectoryStream<Path> ignored = Files.newDirectoryStream(directory)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public void close() throws IOException {
        restore.run();
    }
}
