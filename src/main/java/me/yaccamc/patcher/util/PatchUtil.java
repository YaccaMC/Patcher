package me.yaccamc.patcher.util;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.diff.DiffFormatter;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.ObjectReader;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.revwalk.RevWalk;
import org.eclipse.jgit.treewalk.CanonicalTreeParser;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PatchUtil {
    public static List<RevCommit> getExtraCommits(Repository repository, ObjectId upstreamHead, ObjectId localHead) throws IOException {
        List<RevCommit> extraCommits = new ArrayList<>();

        try (RevWalk walk = new RevWalk(repository)) {
            walk.markStart(walk.parseCommit(localHead));
            walk.markUninteresting(walk.parseCommit(upstreamHead));

            for (RevCommit commit : walk) {
                extraCommits.add(commit);
            }
        }

        return extraCommits;
    }

    public static String generatePatch(Git git, RevCommit commit) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (DiffFormatter diffFormatter = new DiffFormatter(output)) {
            diffFormatter.setRepository(git.getRepository());

            if (commit.getParentCount() > 0) {
                ObjectId parentId = commit.getParent(0).getId();
                ObjectReader reader = git.getRepository().newObjectReader();

                CanonicalTreeParser oldTreeIter = new CanonicalTreeParser();
                oldTreeIter.reset(reader, git.getRepository().parseCommit(parentId).getTree());

                CanonicalTreeParser newTreeIter = new CanonicalTreeParser();
                newTreeIter.reset(reader, commit.getTree());

                diffFormatter.format(oldTreeIter, newTreeIter);
            } else {
                CanonicalTreeParser newTreeIter = new CanonicalTreeParser();
                newTreeIter.reset(git.getRepository().newObjectReader(), commit.getTree());
                diffFormatter.format(null, newTreeIter);
            }
        }

        return output.toString();
    }
}
