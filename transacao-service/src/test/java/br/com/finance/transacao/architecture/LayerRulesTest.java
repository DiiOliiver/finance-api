package br.com.finance.transacao.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS;
import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_USE_FIELD_INJECTION;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

// Copiado do molde do conta-service; só o pacote base muda.
@AnalyzeClasses(packages = LayerRulesTest.BASE_PACKAGE, importOptions = ImportOption.DoNotIncludeTests.class)
class LayerRulesTest {

    static final String BASE_PACKAGE = "br.com.finance.transacao";

    private static final String DOMAIN = BASE_PACKAGE + ".domain..";
    private static final String APPLICATION = BASE_PACKAGE + ".application..";
    private static final String INFRA = BASE_PACKAGE + ".infra..";

    // Exceções base do commons são Java puro e podem ser usadas pelo domínio.
    private static final String COMMONS_EXCEPTION = "br.com.finance.commons.exception..";

    // Sentido único: infra → application → domain.
    // Camada "Infra" opcional enquanto o serviço não tem adaptadores (chegam na E3·T2).
    @ArchTest
    static final ArchRule layersPointInward = layeredArchitecture().consideringAllDependencies()
            .layer("Domain").definedBy(DOMAIN)
            .layer("Application").definedBy(APPLICATION)
            .optionalLayer("Infra").definedBy(INFRA)
            .whereLayer("Infra").mayNotBeAccessedByAnyLayer()
            .whereLayer("Application").mayOnlyBeAccessedByLayers("Infra")
            .whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "Infra");

    // Domínio é Java puro: nada de Spring, Mongo, Jackson, Lombok ou HTTP.
    @ArchTest
    static final ArchRule domainIsPlainJava = classes().that().resideInAPackage(DOMAIN)
            .should().onlyDependOnClassesThat().resideInAnyPackage("java..", DOMAIN, COMMONS_EXCEPTION)
            .because("domain must be plain Java");

    // Application não conhece tecnologia; contratos de shared/ entram aqui quando forem usados.
    @ArchTest
    static final ArchRule applicationIsTechnologyAgnostic = classes().that().resideInAPackage(APPLICATION)
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("java..", APPLICATION, DOMAIN, COMMONS_EXCEPTION)
            .because("application must not depend on frameworks or infrastructure");

    // Injeção sempre por construtor.
    @ArchTest
    static final ArchRule noFieldInjection = NO_CLASSES_SHOULD_USE_FIELD_INJECTION;

    // Logs estruturados, nunca System.out/System.err.
    @ArchTest
    static final ArchRule noStandardStreams = NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS;
}
