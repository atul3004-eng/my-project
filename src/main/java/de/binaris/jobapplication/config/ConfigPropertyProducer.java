package de.binaris.jobapplication.config;

import java.io.IOException;
import java.util.Properties;

import javax.enterprise.inject.Produces;
import javax.enterprise.inject.spi.InjectionPoint;

import de.binaris.jobapplication.annotations.ConfigProperty;

public class ConfigPropertyProducer {

    private static Properties props;

    static {
        props = new Properties();
        try {
            props.load(ConfigPropertyProducer.class.getResourceAsStream("/config.properties"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Produces
    @ConfigProperty
    public static String produceConfigProperty(InjectionPoint ip) {
        String key = ip.getAnnotated().getAnnotation(ConfigProperty.class).value();
        return props.getProperty(key);
    }
}
