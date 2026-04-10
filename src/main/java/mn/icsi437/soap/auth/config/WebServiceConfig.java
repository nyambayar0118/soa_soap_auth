package mn.icsi437.soap.auth.config;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.transport.http.MessageDispatcherServlet;

import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema;

@EnableWs
@Configuration
/**
 * Service configuration class for the soap auth service
 */
public class WebServiceConfig {

    @Bean
    /**
     * Method for configuring message dispatcher servlet from context
     * @param context Application context object
     * @return Created servlet registration bean
     */
    public ServletRegistrationBean<MessageDispatcherServlet> messageDispatcherServlet(
            ApplicationContext context) {

        MessageDispatcherServlet servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(context);
        servlet.setTransformWsdlLocations(true);

        return new ServletRegistrationBean<>(servlet, "/ws/*");
    }

    @Bean(name = "auth")
    /**
     * Method for configuring web service definition language
     * @param userSchema Xsd schema used for configuration
     * @return Created Wsdl object
     */
    public DefaultWsdl11Definition defaultWsdl11Definition(XsdSchema userSchema) {

        DefaultWsdl11Definition wsdl = new DefaultWsdl11Definition();
        wsdl.setPortTypeName("AuthPort");
        wsdl.setLocationUri("/ws");
        wsdl.setTargetNamespace("http://auth.soap.icsi437.mn");
        wsdl.setSchema(userSchema);

        return wsdl;
    }

    @Bean
    /**
     * Method for configuring user created xsd schemas
     * @return Custom xsd schema object
     */
    public XsdSchema userSchema() {
        return new SimpleXsdSchema(new ClassPathResource("xsd/users.xsd"));
    }
}