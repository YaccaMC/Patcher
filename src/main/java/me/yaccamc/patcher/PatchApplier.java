package me.yaccamc.patcher;

import me.yaccamc.patcher.api.Catcher;
import me.yaccamc.patcher.api.FileFilter;
import me.yaccamc.patcher.util.LambdaUtil;
import org.eclipse.jgit.api.ApplyCommand;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

public class PatchApplier implements Closeable {
    private final Git repository;
    private Comparator<File> sorter;
    private Catcher catcher = LambdaUtil.DEFAULT_CATCHER;
    private FileFilter filter = LambdaUtil.DEFAULT_FILE_FILTER;

    public PatchApplier(Git repository) {
        this.repository = repository;
    }

    public PatchApplier setSorter(Comparator<File> sorter) {
        this.sorter = sorter;
        return this;
    }

    public PatchApplier setCatcher(Catcher catcher) {
        this.catcher = catcher;
        return this;
    }

    public PatchApplier setFilter(FileFilter filter) {
        this.filter = filter;
        return this;
    }

    public void applyFile(File patch) throws IOException {
        try (InputStream patchFile = new FileInputStream(patch)) {
            repository.apply().setPatch(patchFile).call();
        } catch (GitAPIException e) {
            throw catcher.catches(e);
        }
    }

    public void applyFolderFiles(File patchesFolder) throws IOException {
        if (sorter == null) {
            throw catcher.catches(new RuntimeException("Messing sorter."));
        }

        try (Stream<Path> stream = Files.list(patchesFolder.toPath())) {
            stream.sorted((f0, f1) -> sorter.compare(f0.toFile(), f1.toFile()))
                    .filter(path -> filter.accept(path.toFile()))
                    .forEachOrdered(patch -> {
                        try (InputStream patchFile = new FileInputStream(patch.toFile())) {
                            ApplyCommand applyCommand = repository.apply();
                            applyCommand.setPatch(patchFile);
                            applyCommand.call();
                        } catch (Exception e) {
                            throw catcher.catches(e);
                        }
                    });
        }
    }

    @Override
    public void close() {
        repository.close();
    }
}
