package com.lms;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ArchitectureTest {

    private static final List<String> MODULES = List.of(
            "masterdata", "customer", "origination", "scoring", "approval", "loan",
            "repayment", "ledger", "collection", "reporting", "notification", "identity");

    private static JavaClasses classes;

    @BeforeAll
    static void importKelas() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.lms");
    }

    @Test
    void modulHanyaDiaksesLewatPaketApi() {
        for (String module : MODULES) {
            String base = "com.lms." + module;
            noClasses()
                    .that().resideOutsideOfPackage(base + "..")
                    .should().dependOnClassesThat(
                            resideInAPackage(base + "..").and(not(resideInAPackage(base + ".api.."))))
                    .because("modul " + module + " hanya boleh diakses lewat paket api-nya")
                    .check(classes);
        }
    }

    @Test
    void tidakAdaKetergantunganMelingkarAntarModul() {
        slices().matching("com.lms.(*)..")
                .should().beFreeOfCycles()
                .check(classes);
    }

    @Test
    void domainTidakBergantungPadaApplicationInfrastructureAtauWeb() {
        noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..application..", "..infrastructure..", "org.springframework.web..", "jakarta.servlet..")
                .because("domain berisi aturan bisnis murni")
                .check(classes);
    }

    @Test
    void applicationTidakBergantungPadaInfrastructure() {
        noClasses()
                .that().resideInAPackage("..application..")
                .should().dependOnClassesThat().resideInAPackage("..infrastructure..")
                .because("application hanya mengenal domain dan antarmuka, bukan implementasi teknis")
                .check(classes);
    }

    @Test
    void sharedKernelTidakBergantungPadaModul() {
        String[] paketModul = MODULES.stream().map(m -> "com.lms." + m + "..").toArray(String[]::new);
        noClasses()
                .that().resideInAPackage("com.lms.common..")
                .should().dependOnClassesThat().resideInAnyPackage(paketModul)
                .because("common adalah dasar yang dipakai semua modul")
                .check(classes);
    }
}