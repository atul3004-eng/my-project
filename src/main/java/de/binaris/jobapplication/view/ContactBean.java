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
import javax.faces.event.AbortProcessingException;
import javax.faces.event.ValueChangeEvent;
import javax.faces.event.ValueChangeListener;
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

import de.binaris.jobapplication.model.Contact;

/**
 * Backing bean for Contact entities.
 */
@Named
@Stateful
@ConversationScoped
public class ContactBean implements Serializable
{
   private static final long serialVersionUID = 1L;

   /*
    * Support creating and retrieving Contact entities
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

   private String customerId;
   
   public String getCustomerId()
   {
      return this.customerId;
   }

   public void setCustomerId(String customerId)
   {
	   this.customerId = customerId;
   }
   
   public void setCustomerValue(ValueChangeEvent event)
   {
	   customerId = (String) event.getNewValue();
   }
   
   private Contact contact;

   public Contact getContact()
   {
      return this.contact;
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
         this.contact = this.example;
      }
      else
      {
         this.contact = findById(getId());
      }
   }

   public Contact findById(Long id)
   {
      return this.entityManager.find(Contact.class, id);
   }

   /*
    * Support updating and deleting Contact entities
    */

   public String update()
   {
      this.conversation.end();

      try
      {
         if (this.id == null)
         {
            this.entityManager.persist(this.contact);
            return "search?faces-redirect=true";
         }
         else
         {
            this.entityManager.merge(this.contact);
            return "view?faces-redirect=true&id=" + this.contact.getId();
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
         Contact deletableEntity = findById(getId());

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
    * Support searching Contact entities with pagination
    */
   private int page;
   private long count;
   private List<Contact> pageItems;

   private Contact example = new Contact();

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

   public Contact getExample()
   {
      return this.example;
   }

   public void setExample(Contact example)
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
      Root<Contact> root = countCriteria.from(Contact.class);
      countCriteria = countCriteria.select(builder.count(root)).where(
            getSearchPredicates(root));
      this.count = this.entityManager.createQuery(countCriteria)
            .getSingleResult();

      // Populate this.pageItems

      CriteriaQuery<Contact> criteria = builder.createQuery(Contact.class);
      root = criteria.from(Contact.class);
      TypedQuery<Contact> query = this.entityManager.createQuery(criteria
            .select(root).where(getSearchPredicates(root)));
      query.setFirstResult(this.page * getPageSize()).setMaxResults(
            getPageSize());
      this.pageItems = query.getResultList();
   }

   private Predicate[] getSearchPredicates(Root<Contact> root)
   {
      CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();
      List<Predicate> predicatesList = new ArrayList<Predicate>();

      String name = this.example.getName();
      if (name != null && !"".equals(name))
      {
         predicatesList.add(builder.like(root.<String> get("name"), '%' + name + '%'));
      }
      String department = this.example.getDepartment();
      if (department != null && !"".equals(department))
      {
         predicatesList.add(builder.like(root.<String> get("department"), '%' + department + '%'));
      }
      String phoneNumber = this.example.getPhoneNumber();
      if (phoneNumber != null && !"".equals(phoneNumber))
      {
         predicatesList.add(builder.like(root.<String> get("phoneNumber"), '%' + phoneNumber + '%'));
      }

      return predicatesList.toArray(new Predicate[predicatesList.size()]);
   }

   public List<Contact> getPageItems()
   {
      return this.pageItems;
   }

   public long getCount()
   {
      return this.count;
   }

   /*
    * Support listing and POSTing back Contact entities (e.g. from inside an
    * HtmlSelectOneMenu)
    */

   public List<Contact> getAll()
   {
      CriteriaQuery<Contact> criteria = this.entityManager
            .getCriteriaBuilder().createQuery(Contact.class);
      return this.entityManager.createQuery(
            criteria.select(criteria.from(Contact.class))).getResultList();
   }

   @Resource
   private SessionContext sessionContext;

   public Converter getConverter()
   {
      final ContactBean ejbProxy = this.sessionContext.getBusinessObject(ContactBean.class);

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
            return String.valueOf(((Contact) value).getId());
         }
      };
   }

   /*
    * Support adding children to bidirectional, one-to-many tables
    */
   private Contact add = new Contact();

   public Contact getAdd()
   {
      return this.add;
   }

   public Contact getAdded()
   {
      Contact added = this.add;
      this.add = new Contact();
      return added;
   }
}