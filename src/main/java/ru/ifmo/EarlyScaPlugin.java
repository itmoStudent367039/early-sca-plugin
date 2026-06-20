package ru.ifmo;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.jetbrains.annotations.NotNull;
import ru.ifmo.config.SecurityExtension;
import ru.ifmo.config.SemgrepScaExtension;
import ru.ifmo.semgrep.di.SemgrepScaComponentsService;
import ru.ifmo.task.GenerateProductionLockfileTask;
import ru.ifmo.task.InstallSemgrepTask;
import ru.ifmo.task.ParseSemgrepScaReportTask;
import ru.ifmo.task.SemgrepCiTask;

public class EarlyScaPlugin implements Plugin<Project> {

    @Override
    public void apply(@NotNull Project project) {
        project.getExtensions().create(
                "productionLocking",
                SecurityExtension.class,
                project.getObjects()
        );
        var semgrepExt = project.getExtensions().create(
                "semgrepSca",
                SemgrepScaExtension.class,
                project.getObjects()
        );
        var semgrepComponents = project.getGradle().getSharedServices().registerIfAbsent(
                "semgrepScaComponents",
                SemgrepScaComponentsService.class,
                spec -> {
                }
        );

        project.getTasks().register("generateProductionLockfile", GenerateProductionLockfileTask.class, task -> {
            task.setGroup("dependency-management");
            task.setDescription("Generates a production-only lockfile for Semgrep dependency scanning");
        });

        var installSemgrep = project.getTasks().register("installSemgrep", InstallSemgrepTask.class, task -> {
            task.setGroup("security");
            task.setDescription("Installs Semgrep into an isolated venv under build/");

            task.getSemgrepVersion().convention(semgrepExt.getSemgrepVersion());
            task.getPythonExecutable().convention(semgrepExt.getPythonExecutable());

            task.getVenvDir().convention(project.getLayout().getBuildDirectory().dir("semgrep/.venv"));
            task.getMarkerFile().convention(project.getLayout().getBuildDirectory().file("semgrep/install.marker"));
        });

        project.getTasks().register("semgrepCi", SemgrepCiTask.class, task -> {
            task.setGroup("security");
            task.setDescription("Runs Semgrep supply-chain scan and saves JSON report");

            task.dependsOn("installSemgrep");

            task.getSemgrepExecutable().convention(
                    installSemgrep.flatMap(t -> t.getVenvDir().file("bin/semgrep")).map(f -> f.getAsFile().getAbsolutePath())
            );
            task.getJsonOutputFile().convention(project.getLayout().getBuildDirectory().file("semgrep-sca.json"));
        });

        project.getTasks().register("printSemgrepScaReport", ParseSemgrepScaReportTask.class, task -> {
            task.setGroup("security");
            task.setDescription("Parses Semgrep SCA report and prints vulnerabilities with upgrade hints");

            task.getReportFile().convention(project.getLayout().getBuildDirectory().file("semgrep-sca.json"));
            task.getSummaryFile().convention(project.getLayout().getBuildDirectory().file("semgrep-sca-summary.txt"));
            task.getFailOnFindings().convention(semgrepExt.getFailOnFindings());
            task.getEnableReachableFiltration().convention(semgrepExt.getEnableReachableFiltration());
            task.getComponents().set(semgrepComponents);
        });
    }
}