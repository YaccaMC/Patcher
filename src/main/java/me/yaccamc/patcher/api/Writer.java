package me.yaccamc.patcher.api;

import java.io.File;
import java.io.IOException;

@FunctionalInterface
public interface Writer {
    void write(String patch, File patchFile) throws IOException;
}
