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

package org.springframework.gradle;

import io.spring.gradle.conventions.settings.ConventionsSettingsPlugin;
import io.spring.gradle.conventions.settings.SpringConventionsExtension;
import org.gradle.api.Project;
import org.gradle.api.initialization.ProjectDescriptor;
import org.gradle.api.initialization.Settings;
import org.gradle.api.plugins.ExtensionContainer;
import org.gradle.api.plugins.PluginManager;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.gradle.develocity.DevelocityPlugin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link SpringSettingsPlugin}.
 *
 * @author Josh Cummings
 */
public class SpringSettingsPluginTests {

	private final Settings settings = mock(Settings.class);

	private final PluginManager pluginManager = mock(PluginManager.class);

	private final ExtensionContainer extensions = mock(ExtensionContainer.class);

	private final ProjectDescriptor root = mock(ProjectDescriptor.class);

	private final SpringSettingsPlugin plugin = new SpringSettingsPlugin();

	private SpringConventionsExtension spring;

	@BeforeEach
	public void setUp() {
		Project project = ProjectBuilder.builder().build();
		this.spring = project.getObjects()
			.newInstance(SpringConventionsExtension.class, project.provider(project::getProjectDir),
					project.getObjects());
		when(this.settings.getPluginManager()).thenReturn(this.pluginManager);
		when(this.settings.getExtensions()).thenReturn(this.extensions);
		when(this.settings.getProviders()).thenReturn(project.getProviders());
		when(this.settings.getRootProject()).thenReturn(this.root);
		when(this.root.getName()).thenReturn("spring-example");
		when(this.extensions.getByType(SpringConventionsExtension.class)).thenReturn(this.spring);
	}

	@Test
	public void applyAppliesDevelocityConventionsPlugin() {
		this.plugin.apply(this.settings);

		verify(this.pluginManager).apply(DevelocityPlugin.class);
	}

	@Test
	public void applyAppliesSpringConventionsSettingsPlugin() {
		this.plugin.apply(this.settings);

		verify(this.pluginManager).apply(ConventionsSettingsPlugin.class);
	}

	@Test
	public void applyDefaultsProjectIdentifierToRootProjectNameAndOrganizationToSpringProjects() {
		this.plugin.apply(this.settings);

		assertThat(this.spring.getProjectIdentifier().get()).isEqualTo("spring-example");
		assertThat(this.spring.getGitHub().getOssRepository().get()).isEqualTo("spring-example");
		assertThat(this.spring.getGitHub().getOrganization().get()).isEqualTo("spring-projects");
	}

	@Test
	public void applyWhenExplicitProjectIdentifierThenItWins() {
		this.plugin.apply(this.settings);
		this.spring.getProjectIdentifier().set("explicit");

		assertThat(this.spring.getProjectIdentifier().get()).isEqualTo("explicit");
	}

}
