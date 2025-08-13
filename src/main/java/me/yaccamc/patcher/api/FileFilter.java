package me.yaccamc.patcher.api;

import java.io.File;

@FunctionalInterface
public interface FileFilter {
    boolean accept(File path);
}
