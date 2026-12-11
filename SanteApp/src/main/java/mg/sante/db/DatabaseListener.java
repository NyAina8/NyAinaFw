package mg.sante.db;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

public class DatabaseListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        Database.initialize(Boolean.parseBoolean(event.getServletContext().getInitParameter("sante.demo-data")));
    }
}
