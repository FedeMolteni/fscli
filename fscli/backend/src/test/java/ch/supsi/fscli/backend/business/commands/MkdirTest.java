package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MkdirTest {

    @Mock
    private FileSystem fileSystemMock; // Mock of the FileSystem singleton

    @Mock
    private DirectoryNode currentDirectoryMock; // Mock of the current working directory

    @InjectMocks
    private MkdirCommand mkdirCommand; // Class under test

    @Test
    void testExecuteSuccess() {
        // 1. Configure mock behavior (stubbing)
        // When the command requests the current directory, return our mock instance
        when(fileSystemMock.getCurrentDirectory()).thenReturn(currentDirectoryMock);

        // Simulate that the directory does not already exist
        when(currentDirectoryMock.contains("newDir")).thenReturn(false);

        // 2. Set command arguments
        mkdirCommand.setArgs(new String[]{"newDir"});

        // 3. Execute the command
        String result = mkdirCommand.execute(fileSystemMock);

        // 4. Assertions & verifications
        // Check that the output corresponds to a successful creation
        assertEquals("Directory 'newDir' created.", result);

        // Key Mockito verification:
        // Ensure that addChild was called exactly once with any DirectoryNode instance
        verify(currentDirectoryMock, times(1)).addChild(any(DirectoryNode.class));
    }

    @Test
    void testExecuteDirectoryAlreadyExists() {
        // 1. Setup: simulate that a directory with this name already exists
        when(fileSystemMock.getCurrentDirectory()).thenReturn(currentDirectoryMock);
        when(currentDirectoryMock.contains("existingDir")).thenReturn(true);

        mkdirCommand.setArgs(new String[]{"existingDir"});

        // 2. Execute the command
        String result = mkdirCommand.execute(fileSystemMock);

        // 3. Verify expected behavior
        assertEquals("Error: directory already exists", result);

        // Ensure addChild was NEVER called since creation should not occur
        verify(currentDirectoryMock, never()).addChild(any());
    }
}
