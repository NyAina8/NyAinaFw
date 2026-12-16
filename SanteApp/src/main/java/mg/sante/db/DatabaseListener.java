package mg.sante.db;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import mg.sante.service.MessageHandler;

public class DatabaseListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        Database.initialize(Boolean.parseBoolean(event.getServletContext().getInitParameter("sante.demo-data")));
        event.getServletContext().setAttribute(MessageHandler.class.getName(), new MessageHandler());
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        MessageHandler handler = (MessageHandler) event.getServletContext().getAttribute(MessageHandler.class.getName());
        if (handler != null) handler.destroy();
    }
}
