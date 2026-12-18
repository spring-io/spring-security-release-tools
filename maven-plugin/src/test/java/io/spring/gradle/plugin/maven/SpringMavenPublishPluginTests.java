/*
 * Copyright 2002-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.spring.gradle.plugin.maven;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import io.spring.gradle.conventions.settings.SpringConventionsExtension;
import org.gradle.api.Project;
import org.gradle.api.publish.PublishingExtension;
import org.gradle.api.publish.maven.MavenPublication;
import org.gradle.api.publish.maven.internal.publication.MavenPomInternal;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link SpringMavenPublishPlugin}.
 *
 * @author Josh Cummings
 */
public class SpringMavenPublishPluginTests {

	@TempDir
	private File projectDir;

	private Project project;

	@BeforeEach
	public void setUp() throws IOException {
		Files.writeString(this.projectDir.toPath().resolve("LICENSE"), "Apache License\nVersion 2.0\n");
		this.project = project(this.projectDir, "mavenJavaTests");
	}

	@Test
	public void applyWhenJavaThenMavenJavaPublicationExists() {
		assertThat(publishing(this.project).getPublications().findByName("mavenJava")).isNotNull();
	}

	@Test
	public void applyWhenJavaThenLocalRepositoryExists() {
		assertThat(publishing(this.project).getRepositories().findByName("local")).isNotNull();
	}

	@Test
	public void applyThenLegalConventionsApplied() {
		assertThat(this.project.getTasks().findByName("prepareLegalResources")).isNotNull();
	}

	@Test
	public void applyThenNoLongerRegistersCheckMavenPomLicense() {
		assertThat(this.project.getTasks().findByName("checkMavenPomLicense")).isNull();
	}

	@Test
	public void pomWhenApacheLicenseThenSingleApacheLicense() {
		var pom = mavenJavaPom(this.project);
		assertThat(pom.getLicenses()).hasSize(1);
		var license = pom.getLicenses().iterator().next();
		assertThat(license.getName().get()).isEqualTo("Apache License, Version 2.0");
		assertThat(license.getUrl().get()).isEqualTo("https://www.apache.org/licenses/LICENSE-2.0");
	}

	@Test
	public void pomWhenPluginAppliedThenPomConventionsApplied() {
		var pom = mavenJavaPom(this.project);
		assertThat(pom.getName().get()).isEqualTo(this.project.getName());
		assertThat(pom.getUrl().get()).isEqualTo("https://spring.io/projects/spring-test");
		assertThat(pom.getDevelopers()).hasSize(1);
	}

	@Test
	public void applyWhenJavaGradlePluginThenNoMavenJavaPublication() {
		Project other = ProjectBuilder.builder().build();
		register(other, "spring-test");
		other.getPluginManager().apply("java-gradle-plugin");
		other.getPluginManager().apply(SpringMavenPublishPlugin.class);

		assertThat(publishing(other).getPublications().findByName("mavenJava")).isNull();
	}

	private static Project project(File dir, String name) {
		Project project = ProjectBuilder.builder().withProjectDir(dir).withName(name).build();
		register(project, "spring-test");
		project.getPluginManager().apply("java");
		project.getPluginManager().apply(SpringMavenPublishPlugin.class);
		return project;
	}

	/**
	 * Registers the {@code spring} extension that {@code io.spring.conventions.settings}
	 * adds to every project in a real build.
	 */
	private static void register(Project project, String projectIdentifier) {
		SpringConventionsExtension spring = project.getObjects()
			.newInstance(SpringConventionsExtension.class, project.provider(project::getProjectDir),
					project.getObjects());
		spring.getProjectIdentifier().set(projectIdentifier);
		project.getExtensions().add(SpringConventionsExtension.class, "spring", spring);
	}

	private static PublishingExtension publishing(Project project) {
		return project.getExtensions().getByType(PublishingExtension.class);
	}

	private static MavenPomInternal mavenJavaPom(Project project) {
		var publication = (MavenPublication) publishing(project).getPublications().getByName("mavenJava");
		return (MavenPomInternal) publication.getPom();
	}

}
