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
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.persistence.PersistenceContextType;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.validation.ValidationException;

import de.binaris.jobapplication.model.Customer;
import de.binaris.jobapplication.view.CustomerBean;

/**
 * Backing bean for Customer entities.
 */
@Named
@Stateful
@ConversationScoped
public class CustomerBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private Long id;

	public Long getId() {
		return this.id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	private Customer customer;

	public void setCustomer(Customer customer) {
		this.customer = customer;
	}

	public Customer getCustomer() {
		return this.customer;
	}
	
	@Inject
	private Conversation conversation;

	@PersistenceContext(type = PersistenceContextType.EXTENDED)
	private EntityManager entityManager;

	public String create() {

		this.conversation.begin();
		return "create?faces-redirect=true";
	}

	public void retrieve() {

		if (FacesContext.getCurrentInstance().isPostback()) {
			return;
		}

		if (this.conversation.isTransient()) {
			this.conversation.begin();
		}

		if (this.id == null) {
			this.customer = this.example;
		} else {
			this.customer = findById(getId());
		}
	}

	public Customer findById(Long id) {
		return this.entityManager.find(Customer.class, id);
	}

	public Customer findByLogin(String login) {
        TypedQuery<Customer> typedQuery = this.entityManager.createNamedQuery(Customer.FIND_BY_LOGIN, Customer.class);
        typedQuery.setParameter("login", login);
        try {
            return typedQuery.getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
	}
	
	public Customer findCustomer(String login, String pwd) {
		TypedQuery<Customer> typedQuery = this.entityManager.createNamedQuery(Customer.FIND_BY_LOGIN_PASSWORD, Customer.class);
		typedQuery.setParameter("login", login);
		typedQuery.setParameter("password", pwd);
		try {
			return typedQuery.getSingleResult();
		} catch (NoResultException e) {
			return null;
		}
	}
	
	public String createNew() {
		this.conversation.end();

		try {
			if (this.id == null) {
				this.entityManager.persist(this.customer);
				return "signon?faces-redirect=true";
			} else {
				this.entityManager.merge(this.customer);
				return "signon?faces-redirect=true&id=" + this.customer.getId();
			}
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(e.getMessage()));
			return null;
		}
	}

	public String update() {
		this.conversation.end();
		
		try {
			if (this.id == null) {
				this.entityManager.persist(this.customer);
				return "search?faces-redirect=true";
			} else {
				this.entityManager.merge(this.customer);
				return "view?faces-redirect=true&id=" + this.customer.getId();
			}
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(e.getMessage()));
			return null;
		}
	}
	
	public String delete() {
		this.conversation.end();

		try {
			Customer deletableEntity = findById(getId());
			this.entityManager.remove(deletableEntity);
			this.entityManager.flush();
			return "search?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(e.getMessage()));
			return null;
		}
	}

    public boolean doesLoginAlreadyExist(final String login) {
        if (login == null)
            throw new ValidationException("Login cannot be null");
        // Login has to be unique
        TypedQuery<Customer> typedQuery = this.entityManager.createNamedQuery(Customer.FIND_BY_LOGIN, Customer.class);
        typedQuery.setParameter("login", login);
        try {
            typedQuery.getSingleResult();
            return true;
        } catch (NoResultException e) {
            return false;
        }
    }
    
	private int page;
	private long count;
	private List<Customer> pageItems;

	private Customer example = new Customer();

	public int getPage() {
		return this.page;
	}

	public void setPage(int page) {
		this.page = page;
	}

	public int getPageSize() {
		return 10;
	}

	public Customer getExample() {
		return this.example;
	}

	public void setExample(Customer example) {
		this.example = example;
	}

	public void search() {
		this.page = 0;
	}

	public void paginate() {

		if (this.id == null) {
			this.customer = this.example;
		} else {
			this.customer = findById(getId());
		}

		CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

		// Populate this.count
		CriteriaQuery<Long> countCriteria = builder.createQuery(Long.class);
		Root<Customer> root = countCriteria.from(Customer.class);
		countCriteria = countCriteria.select(builder.count(root)).where(
				getSearchPredicates(root));
		this.count = this.entityManager.createQuery(countCriteria)
				.getSingleResult();

		// Populate this.pageItems
		CriteriaQuery<Customer> criteria = builder.createQuery(Customer.class);
		root = criteria.from(Customer.class);
		TypedQuery<Customer> query = this.entityManager.createQuery(criteria
				.select(root).where(getSearchPredicates(root)));
		query.setFirstResult(this.page * getPageSize()).setMaxResults(
				getPageSize());
		this.pageItems = query.getResultList();

		if (this.customer != null) {
			this.pageItems = new ArrayList<Customer>();
			this.pageItems.add(this.customer);
		}
	}

	private Predicate[] getSearchPredicates(Root<Customer> root) {

		CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();
		List<Predicate> predicatesList = new ArrayList<Predicate>();

		String firstName = this.example.getFirstName();
		if (firstName != null && !"".equals(firstName)) {
			predicatesList.add(builder.like(root.<String> get("firstName"),
					'%' + firstName + '%'));
		}
		String familyName = this.example.getFamilyName();
		if (familyName != null && !"".equals(familyName)) {
			predicatesList.add(builder.like(root.<String> get("familyName"),
					'%' + familyName + '%'));
		}
		String phone = this.example.getPhone();
		if (phone != null && !"".equals(phone)) {
			predicatesList.add(builder.like(root.<String> get("phone"),
					'%' + phone + '%'));
		}
		String email = this.example.getEmail();
		if (email != null && !"".equals(email)) {
			predicatesList.add(builder.like(root.<String> get("email"),
					'%' + email + '%'));
		}
		String login = this.example.getLogin();
		if (login != null && !"".equals(login)) {
			predicatesList.add(builder.like(root.<String> get("login"),
					'%' + login + '%'));
		}
		return predicatesList.toArray(new Predicate[predicatesList.size()]);
	}

	public List<Customer> getPageItems() {
		return this.pageItems;
	}

	public long getCount() {
		return this.count;
	}

	public List<Customer> getAll() {

		CriteriaQuery<Customer> criteria = this.entityManager
				.getCriteriaBuilder().createQuery(Customer.class);
		return this.entityManager.createQuery(
				criteria.select(criteria.from(Customer.class))).getResultList();
	}

	@Resource
	private SessionContext sessionContext;

	public Converter getConverter() {

		final CustomerBean ejbProxy = this.sessionContext
				.getBusinessObject(CustomerBean.class);

		return new Converter() {

			@Override
			public Object getAsObject(FacesContext context,
					UIComponent component, String value) {

				return ejbProxy.findById(Long.valueOf(value));
			}

			@Override
			public String getAsString(FacesContext context,
					UIComponent component, Object value) {

				if (value == null) {
					return "";
				}
				return String.valueOf(((Customer) value).getId());
			}
		};
	}

	private Customer add = new Customer();

	public Customer getAdd() {
		return this.add;
	}

	public Customer getAdded() {
		Customer added = this.add;
		this.add = new Customer();
		return added;
	}
}