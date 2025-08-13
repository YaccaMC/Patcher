package me.yaccamc.patcher.api;

import org.eclipse.jgit.revwalk.RevCommit;

@FunctionalInterface
public interface Namer {
    String name(RevCommit commit, int index);
}
