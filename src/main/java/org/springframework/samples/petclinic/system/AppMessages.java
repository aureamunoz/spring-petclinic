package org.springframework.samples.petclinic.system;

import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import io.quarkus.qute.TemplateExtension;

@TemplateExtension(namespace = "msg", matchRegex = ".*")
public class AppMessages {

	static String resolve(String name) {
		String key = name.replace('_', '.');
		try {
			ResourceBundle bundle = ResourceBundle.getBundle("messages.msg", Locale.ROOT);
			return bundle.getString(key);
		}
		catch (MissingResourceException e) {
			return key;
		}
	}

}
