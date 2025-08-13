import org.eclipse.jgit.api.Git;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.diff.DiffFormatter;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.ObjectReader;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.revwalk.RevWalk;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.eclipse.jgit.treewalk.CanonicalTreeParser;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;


public class PatchTest {
    @Test
    public void test() {
        try (OutputStream o = new FileOutputStream("D:\\Patcher\\src\\test\\resources\\test.patches");
             Git repo = Git.open(new File("D:\\Patcher\\src\\test\\resources\\local\\.git"))) {
//            o.write(PatcherUtil.generatePatchBetweenCommits(
//                    repo.getRepository(),
//                    "38f603adcfde30e6dc117beeeea3a19a975f6b6e",
//                    "8c904cfbfea945a81f19656eb9e4a7969bcd2120"
//            ).getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) throws IOException, GitAPIException {
        // 1. 打开本地仓库
        FileRepositoryBuilder builder = new FileRepositoryBuilder();
        Repository repository = builder.setGitDir(new File("D:\\Patcher\\test_executor_local\\.git"))
                .readEnvironment()
                .findGitDir()
                .build();

        try (Git git = new Git(repository)) {
            // 2. 获取上游引用（假设上游名为origin，分支为master）
            String upstreamRef = "refs/remotes/upstream/master";
            String localRef = "refs/heads/master";

            // 3. 比较本地和上游
            ObjectId upstreamHead = repository.resolve(upstreamRef);
            ObjectId localHead = repository.resolve(localRef);

            if (upstreamHead == null || localHead == null) {
                System.err.println("无法解析上游或本地引用");
                return;
            }

            // 4. 找出本地比上游多的提交
            List<RevCommit> extraCommits = getExtraCommits(repository, upstreamHead, localHead);

            // 5. 为每个提交生成补丁
            for (RevCommit commit : extraCommits) {
                String patch = generatePatch(git, commit);
                File file = new File("D:\\Patcher\\patches\\" + commit.getId().getName());
                Files.writeString(file.toPath(), patch, StandardCharsets.UTF_8);
            }
        }
    }

    private static List<RevCommit> getExtraCommits(Repository repository, ObjectId upstreamHead, ObjectId localHead) throws IOException {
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

    private static String generatePatch(Git git, RevCommit commit) throws IOException {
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
                // 初始提交，没有父提交
                CanonicalTreeParser newTreeIter = new CanonicalTreeParser();
                newTreeIter.reset(git.getRepository().newObjectReader(), commit.getTree());
                diffFormatter.format(null, newTreeIter);
            }
        }

        return output.toString();
    }
}
