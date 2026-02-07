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

import de.binaris.jobapplication.model.Nationality;

/**
 * Backing bean for Nationality entities.
 */
@Named
@Stateful
@ConversationScoped
public class NationalityBean implements Serializable
{
   private static final long serialVersionUID = 1L;

   /*
    * Support creating and retrieving Nationality entities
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

   private Nationality nationality;

   public Nationality getNationality()
   {
      return this.nationality;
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
         this.nationality = this.example;
      }
      else
      {
         this.nationality = findById(getId());
      }
   }

   public Nationality findById(Long id)
   {
      return this.entityManager.find(Nationality.class, id);
   }

   /*
    * Support updating and deleting Nationality entities
    */
   public String update()
   {
      this.conversation.end();

      try
      {
         if (this.id == null)
         {
            this.entityManager.persist(this.nationality);
            return "search?faces-redirect=true";
         }
         else
         {
            this.entityManager.merge(this.nationality);
            return "view?faces-redirect=true&id=" + this.nationality.getId();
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
         Nationality deletableEntity = findById(getId());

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
    * Support searching Nationality entities with pagination
    */
   private int page;
   private long count;
   private List<Nationality> pageItems;

   private Nationality example = new Nationality();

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

   public Nationality getExample()
   {
      return this.example;
   }

   public void setExample(Nationality example)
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
      Root<Nationality> root = countCriteria.from(Nationality.class);
      countCriteria = countCriteria.select(builder.count(root)).where(
            getSearchPredicates(root));
      this.count = this.entityManager.createQuery(countCriteria)
            .getSingleResult();

      // Populate this.pageItems
      CriteriaQuery<Nationality> criteria = builder.createQuery(Nationality.class);
      root = criteria.from(Nationality.class);
      TypedQuery<Nationality> query = this.entityManager.createQuery(criteria
            .select(root).where(getSearchPredicates(root)));
      query.setFirstResult(this.page * getPageSize()).setMaxResults(
            getPageSize());
      this.pageItems = query.getResultList();
   }

   private Predicate[] getSearchPredicates(Root<Nationality> root)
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

   public List<Nationality> getPageItems()
   {
      return this.pageItems;
   }

   public long getCount()
   {
      return this.count;
   }

   /*
    * Support listing and POSTing back Nationality entities (e.g. from inside an
    * HtmlSelectOneMenu)
    */
   public List<Nationality> getAll()
   {
      CriteriaQuery<Nationality> criteria = this.entityManager
            .getCriteriaBuilder().createQuery(Nationality.class);
      return this.entityManager.createQuery(
            criteria.select(criteria.from(Nationality.class))).getResultList();
   }

   @Resource
   private SessionContext sessionContext;

   public Converter getConverter()
   {
      final NationalityBean ejbProxy = this.sessionContext.getBusinessObject(NationalityBean.class);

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
            return String.valueOf(((Nationality) value).getId());
         }
      };
   }

   /*
    * Support adding children to bidirectional, one-to-many tables
    */
   private Nationality add = new Nationality();

   public Nationality getAdd()
   {
      return this.add;
   }

   public Nationality getAdded()
   {
      Nationality added = this.add;
      this.add = new Nationality();
      return added;
   }
}