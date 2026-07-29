package cn.sunline.cls.base.facility.monitor;

import org.hibernate.SessionFactory;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.event.service.spi.EventListenerRegistry;
import org.hibernate.event.spi.EventType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.PersistenceContext;

@SuppressWarnings("unchecked")
@Component
public class MonitorEntityRegistry {
  @PersistenceContext(unitName = "default")
  private EntityManager em;
  @Autowired
  private ClsPreUpdateEventListener clsPreUpdateEventListener;

  @PostConstruct
  public void registerListeners() {
    EntityManagerFactory entityManagerFactory = em.getEntityManagerFactory();
    SessionFactory sessionFactory = entityManagerFactory.unwrap(SessionFactory.class);
    EventListenerRegistry eventListenerRegistry = ((SessionFactoryImplementor) sessionFactory).getServiceRegistry()
        .getService(EventListenerRegistry.class);
    eventListenerRegistry.prependListeners(EventType.PRE_INSERT, clsPreUpdateEventListener);
    eventListenerRegistry.prependListeners(EventType.PRE_UPDATE, clsPreUpdateEventListener);
  }

}
