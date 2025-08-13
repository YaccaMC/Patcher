package me.yaccamc.patcher.api;

@FunctionalInterface
public interface Catcher {
    RuntimeException catches(Exception e);
}
