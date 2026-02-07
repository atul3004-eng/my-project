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

import de.binaris.jobapplication.model.Mrmrs;

/**
 * Backing bean for Mrmrs entities.
 */
@Named
@Stateful
@ConversationScoped
public class MrmrsBean implements Serializable
{
   private static final long serialVersionUID = 1L;

   /*
    * Support creating and retrieving Mrmrs entities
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

   private Mrmrs mrmrs;

   public Mrmrs getMrmrs()
   {
      return this.mrmrs;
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
         this.mrmrs = this.example;
      }
      else
      {
         this.mrmrs = findById(getId());
      }
   }

   public Mrmrs findById(Long id)
   {
      return this.entityManager.find(Mrmrs.class, id);
   }

   /*
    * Support updating and deleting Mrmrs entities
    */
   public String update()
   {
      this.conversation.end();

      try
      {
         if (this.id == null)
         {
            this.entityManager.persist(this.mrmrs);
            return "search?faces-redirect=true";
         }
         else
         {
            this.entityManager.merge(this.mrmrs);
            return "view?faces-redirect=true&id=" + this.mrmrs.getId();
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
         Mrmrs deletableEntity = findById(getId());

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
    * Support searching Mrmrs entities with pagination
    */
   private int page;
   private long count;
   private List<Mrmrs> pageItems;

   private Mrmrs example = new Mrmrs();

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

   public Mrmrs getExample()
   {
      return this.example;
   }

   public void setExample(Mrmrs example)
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
      Root<Mrmrs> root = countCriteria.from(Mrmrs.class);
      countCriteria = countCriteria.select(builder.count(root)).where(
            getSearchPredicates(root));
      this.count = this.entityManager.createQuery(countCriteria)
            .getSingleResult();

      // Populate this.pageItems
      CriteriaQuery<Mrmrs> criteria = builder.createQuery(Mrmrs.class);
      root = criteria.from(Mrmrs.class);
      TypedQuery<Mrmrs> query = this.entityManager.createQuery(criteria
            .select(root).where(getSearchPredicates(root)));
      query.setFirstResult(this.page * getPageSize()).setMaxResults(
            getPageSize());
      this.pageItems = query.getResultList();
   }

   private Predicate[] getSearchPredicates(Root<Mrmrs> root)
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

   public List<Mrmrs> getPageItems()
   {
      return this.pageItems;
   }

   public long getCount()
   {
      return this.count;
   }

   /*
    * Support listing and POSTing back Mrmrs entities (e.g. from inside an
    * HtmlSelectOneMenu)
    */
   public List<Mrmrs> getAll()
   {
      CriteriaQuery<Mrmrs> criteria = this.entityManager
            .getCriteriaBuilder().createQuery(Mrmrs.class);
      return this.entityManager.createQuery(
            criteria.select(criteria.from(Mrmrs.class))).getResultList();
   }

   @Resource
   private SessionContext sessionContext;

   public Converter getConverter()
   {
      final MrmrsBean ejbProxy = this.sessionContext.getBusinessObject(MrmrsBean.class);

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
            return String.valueOf(((Mrmrs) value).getId());
         }
      };
   }

   /*
    * Support adding children to bidirectional, one-to-many tables
    */
   private Mrmrs add = new Mrmrs();

   public Mrmrs getAdd()
   {
      return this.add;
   }

   public Mrmrs getAdded()
   {
      Mrmrs added = this.add;
      this.add = new Mrmrs();
      return added;
   }
}