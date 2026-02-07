package de.binaris.jobapplication.view;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.Resource;
import javax.ejb.SessionContext;
import javax.ejb.Stateful;
import javax.enterprise.context.Conversation;
import javax.enterprise.context.ConversationScoped;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.PersistenceContextType;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import de.binaris.jobapplication.model.Advertising;

/**
 * Backing bean for Advertising entities.
 */
@Named
@Stateful
@ConversationScoped
public class AdvertisingBean implements Serializable
{
   private static final long serialVersionUID = 1L;

   /*
    * Support creating and retrieving Advertising entities
    */
   private Long id;

   public Long getId()
   {
      return this.id;
   }

   public void setId(Long id)
   {
      this.id = id;
   }

   private Advertising advertising;

   public Advertising getAdvertising()
   {
      return this.advertising;
   }

   @Inject
   private Conversation conversation;

   @PersistenceContext(type = PersistenceContextType.EXTENDED)
   private EntityManager entityManager;

   public String create()
   {
      this.conversation.begin();
      return "create?faces-redirect=true";
   }

   public void retrieve()
   {
      if (FacesContext.getCurrentInstance().isPostback())
      {
         return;
      }

      if (this.conversation.isTransient())
      {
         this.conversation.begin();
      }

      if (this.id == null)
      {
         this.advertising = this.example;
      }
      else
      {
         this.advertising = findById(getId());
      }
   }

   public Advertising findById(Long id)
   {
      return this.entityManager.find(Advertising.class, id);
   }

   /*
    * Support updating and deleting Advertising entities
    */
   public String update()
   {
      this.conversation.end();

      try
      {
         if (this.id == null)
         {
            this.entityManager.persist(this.advertising);
            return "search?faces-redirect=true";
         }
         else
         {
            this.entityManager.merge(this.advertising);
            return "view?faces-redirect=true&id=" + this.advertising.getId();
         }
      }
      catch (Exception e)
      {
         FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(e.getMessage()));
         return null;
      }
   }

   public String delete()
   {
      this.conversation.end();

      try
      {
         Advertising deletableEntity = findById(getId());

         this.entityManager.remove(deletableEntity);
         this.entityManager.flush();
         return "search?faces-redirect=true";
      }
      catch (Exception e)
      {
         FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(e.getMessage()));
         return null;
      }
   }

   /*
    * Support searching Advertising entities with pagination
    */
   private int page;
   private long count;
   private List<Advertising> pageItems;

   private Advertising example = new Advertising();

   public int getPage()
   {
      return this.page;
   }

   public void setPage(int page)
   {
      this.page = page;
   }

   public int getPageSize()
   {
      return 10;
   }

   public Advertising getExample()
   {
      return this.example;
   }

   public void setExample(Advertising example)
   {
      this.example = example;
   }

   public void search()
   {
      this.page = 0;
   }

   public void paginate()
   {
      CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

      // Populate this.count
      CriteriaQuery<Long> countCriteria = builder.createQuery(Long.class);
      Root<Advertising> root = countCriteria.from(Advertising.class);
      countCriteria = countCriteria.select(builder.count(root)).where(
            getSearchPredicates(root));
      this.count = this.entityManager.createQuery(countCriteria)
            .getSingleResult();

      // Populate this.pageItems
      CriteriaQuery<Advertising> criteria = builder.createQuery(Advertising.class);
      root = criteria.from(Advertising.class);
      TypedQuery<Advertising> query = this.entityManager.createQuery(criteria
            .select(root).where(getSearchPredicates(root)));
      query.setFirstResult(this.page * getPageSize()).setMaxResults(
            getPageSize());
      this.pageItems = query.getResultList();
   }

   private Predicate[] getSearchPredicates(Root<Advertising> root)
   {
      CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();
      List<Predicate> predicatesList = new ArrayList<Predicate>();

      String name = this.example.getName();
      if (name != null && !"".equals(name))
      {
         predicatesList.add(builder.like(root.<String> get("name"), '%' + name + '%'));
      }
      return predicatesList.toArray(new Predicate[predicatesList.size()]);
   }

   public List<Advertising> getPageItems()
   {
      return this.pageItems;
   }

   public long getCount()
   {
      return this.count;
   }

   /*
    * Support listing and POSTing back Advertising entities (e.g. from inside an
    * HtmlSelectOneMenu)
    */
   public List<Advertising> getAll()
   {
      CriteriaQuery<Advertising> criteria = this.entityManager
            .getCriteriaBuilder().createQuery(Advertising.class);
      return this.entityManager.createQuery(
            criteria.select(criteria.from(Advertising.class))).getResultList();
   }

   @Resource
   private SessionContext sessionContext;

   public Converter getConverter()
   {
      final AdvertisingBean ejbProxy = this.sessionContext.getBusinessObject(AdvertisingBean.class);

      return new Converter()
      {
         @Override
         public Object getAsObject(FacesContext context,
               UIComponent component, String value)
         {
            return ejbProxy.findById(Long.valueOf(value));
         }

         @Override
         public String getAsString(FacesContext context,
               UIComponent component, Object value)
         {
            if (value == null)
            {
               return "";
            }

            return String.valueOf(((Advertising) value).getId());
         }
      };
   }

   /*
    * Support adding children to bidirectional, one-to-many tables
    */
   private Advertising add = new Advertising();

   public Advertising getAdd()
   {
      return this.add;
   }

   public Advertising getAdded()
   {
      Advertising added = this.add;
      this.add = new Advertising();
      return added;
   }
}