package me.yaccamc.patcher;

import me.yaccamc.patcher.api.Catcher;
import me.yaccamc.patcher.api.Namer;
import me.yaccamc.patcher.api.Writer;
import me.yaccamc.patcher.util.LambdaUtil;
import me.yaccamc.patcher.util.PatchUtil;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.revwalk.RevCommit;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PatchBuilder implements Closeable {
    private final Git upstream;
    private final Git downstream;
    private Catcher catcher = LambdaUtil.DEFAULT_CATCHER;
    private Namer namer = null;
    private Writer writer = null;
    private List<RevCommit> extraCommits = new ArrayList<>();

    public PatchBuilder(Repository upstream, Repository downstream) {
        this.upstream = new Git(upstream);
        this.downstream = new Git(downstream);
    }

    public PatchBuilder setCatcher(Catcher catcher) {
        this.catcher = catcher;
        return this;
    }

    public PatchBuilder setNamer(Namer namer) {
        this.namer = namer;
        return this;
    }

    public PatchBuilder setWriter(Writer writer) {
        this.writer = writer;
        return this;
    }

    public PatchBuilder diff(String upstreamRef, String downstreamRef) {
        Repository upstreamRepository = upstream.getRepository();
        Repository downstreamRepository = downstream.getRepository();
        try {
            ObjectId upstreamHead = upstreamRepository.resolve(upstreamRef);
            ObjectId downstreamHead = downstreamRepository.resolve(downstreamRef);

            if (upstreamHead == null || downstreamHead == null) {
                throw catcher.catches(
                        new RuntimeException("Unable to resolve upstream or local references.")
                );
            }

            this.extraCommits =
                    PatchUtil.getExtraCommits(downstreamRepository, upstreamHead, downstreamHead);
        } catch (IOException e) {
            throw catcher.catches(e);
        }

        return this;
    }

    public void build(File patchesFolder) {
        if (namer == null) {
            throw catcher.catches(new RuntimeException("Missing Namer."));
        }

        if (writer == null) {
            throw catcher.catches(new RuntimeException("Writer Namer."));
        }

        if (!patchesFolder.exists()) {
            patchesFolder.mkdirs();
        }

        try {
            for (int i = 0; i < extraCommits.size(); i++) {
                RevCommit revCommit = extraCommits.get(i);
                String patchStr = PatchUtil.generatePatch(downstream, revCommit);
                File patchFile = new File(patchesFolder, namer.name(revCommit, i));

                writer.write(patchStr, patchFile);
            }
        } catch (IOException e) {
            throw catcher.catches(e);
        }
    }

    @Override
    public void close() {
        upstream.close();
        downstream.close();
    }
}
