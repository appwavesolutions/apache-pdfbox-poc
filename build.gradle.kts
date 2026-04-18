plugins {
    java
    id("org.springframework.boot") version "3.3.5"
    id("io.spring.dependency-management") version "1.1.6"
}

group = "com.apachepdfbox.poc"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.apache.pdfbox:pdfbox:3.0.3")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.register<JavaExec>("fillCerfa") {
    group = "cerfa"
    description =
        "Remplit le Cerfa (classpath: pdf/cerfa_15497-03.pdf) → build/cerfa/<nom>_remplie.pdf, ou modèle démo si absent."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.apachepdfbox.poc.cerfa.CerfaFillCli")
    workingDir = layout.projectDirectory.asFile
    val argList = mutableListOf<String>()
    if (project.hasProperty("cerfaOutput")) {
        argList.add("--output=" + project.property("cerfaOutput").toString())
    }
    if (project.hasProperty("cerfaTemplate")) {
        argList.add("--template=" + project.property("cerfaTemplate").toString())
    }
    args(argList)
    doFirst {
        layout.buildDirectory.dir("cerfa").get().asFile.mkdirs()
    }
}

tasks.register<JavaExec>("generateInvoice") {
    group = "invoice"
    description = "Génère une facture PDF from scratch (PDFBox) → build/invoice/facture.pdf."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.apachepdfbox.poc.invoice.InvoicePdfCli")
    workingDir = layout.projectDirectory.asFile
    val argList = mutableListOf<String>()
    if (project.hasProperty("invoiceOutput")) {
        argList.add("--output=" + project.property("invoiceOutput").toString())
    }
    args(argList)
    doFirst {
        layout.buildDirectory.dir("invoice").get().asFile.mkdirs()
    }
}

tasks.register<JavaExec>("listCerfaFields") {
    group = "cerfa"
    description = "Affiche les noms des champs AcroForm d'un PDF (argument: chemin du fichier)."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.apachepdfbox.poc.cerfa.CerfaListFieldsCli")
    workingDir = layout.projectDirectory.asFile
    if (project.hasProperty("pdf")) {
        args(project.property("pdf").toString())
    }
}
