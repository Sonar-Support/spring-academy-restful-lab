package spring.academy.restful.hsqldb;

import org.hsqldb.server.Server;
import org.hsqldb.server.ServerAcl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PropertiesLoaderUtils;

import java.io.IOException;
import java.io.PrintWriter;

@Configuration
@Profile("dev")
public class HsqldbServer {

    private static final Logger logger = LoggerFactory.getLogger(HsqldbServer.class);

    @Value("classpath:/devdb/hsqldb.properties")
    private Resource hsqldbProperties;

    /**
     * Starts hsqldb in server mode. We can do the same from the command line:
     * $ java -cp $MAVEN_REPO_HOME/org/hsqldb/hsqldb/2.5.2/hsqldb-2.5.2.jar org.hsqldb.server.Server --database.0 mem:rewards --dbname.0 rewards
     * Hsqldb server will be running in a different process though.
     * <p>
     * The container starts the server after creating this bean (initMethod) and stops it on shutdown (destroyMethod),
     * so the same instance is both started and stopped.
     */
    @Bean(initMethod = "start", destroyMethod = "stop")
    public Server hsqlServer() {
        try {
            Server server = new Server();
            server.setProperties(PropertiesLoaderUtils.loadProperties(hsqldbProperties));
            // With this you should see the startup sequence messages in the log
            PrintWriter hsqldbOutput = new PrintWriter(new LineLoggingWriter(logger::info));
            server.setLogWriter(hsqldbOutput);
            server.setErrWriter(hsqldbOutput);
            return server;
        } catch (IOException | ServerAcl.AclFormatException e) {
            throw new RuntimeException(e);
        }
    }
}
