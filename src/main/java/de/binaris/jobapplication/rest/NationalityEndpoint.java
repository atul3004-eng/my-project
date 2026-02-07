package de.binaris.jobapplication.rest;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.ws.rs.*;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.core.UriBuilder;

import de.binaris.jobapplication.model.Nationality;
import de.binaris.jobapplication.rest.dto.NationalityDTO;

@Stateless
@Path("/nationalitys")
public class NationalityEndpoint
{
   @PersistenceContext(unitName = "JobapplicationPU")
   private EntityManager em;

   @POST
   @Consumes("application/json")
   public Response create(NationalityDTO dto)
   {
      Nationality entity = dto.fromDTO(null, em);
      em.persist(entity);
      return Response.created(UriBuilder.fromResource(NationalityEndpoint.class).path(String.valueOf(entity.getId())).build()).build();
   }

   @DELETE
   @Path("/{id:[0-9][0-9]*}")
   public Response deleteById(@PathParam("id") Long id)
   {
      Nationality entity = em.find(Nationality.class, id);
      if (entity == null)
      {
         return Response.status(Status.NOT_FOUND).build();
      }
      em.remove(entity);
      return Response.noContent().build();
   }

   @GET
   @Path("/{id:[0-9][0-9]*}")
   @Produces("application/json")
   public Response findById(@PathParam("id") Long id)
   {
      TypedQuery<Nationality> findByIdQuery = em.createQuery("SELECT DISTINCT n FROM Nationality n WHERE n.id = :entityId ORDER BY n.id", Nationality.class);
      findByIdQuery.setParameter("entityId", id);
      Nationality entity;
      try
      {
         entity = findByIdQuery.getSingleResult();
      }
      catch (NoResultException nre)
      {
         entity = null;
      }
      if (entity == null)
      {
         return Response.status(Status.NOT_FOUND).build();
      }
      NationalityDTO dto = new NationalityDTO(entity);
      return Response.ok(dto).build();
   }

   @GET
   @Produces("application/json")
   public List<NationalityDTO> listAll()
   {
      final List<Nationality> searchResults = em.createQuery("SELECT DISTINCT n FROM Nationality n ORDER BY n.id", Nationality.class).getResultList();
      final List<NationalityDTO> results = new ArrayList<NationalityDTO>();
      for (Nationality searchResult : searchResults)
      {
         NationalityDTO dto = new NationalityDTO(searchResult);
         results.add(dto);
      }
      return results;
   }

   @PUT
   @Path("/{id:[0-9][0-9]*}")
   @Consumes("application/json")
   public Response update(@PathParam("id") Long id, NationalityDTO dto)
   {
      TypedQuery<Nationality> findByIdQuery = em.createQuery("SELECT DISTINCT n FROM Nationality n WHERE n.id = :entityId ORDER BY n.id", Nationality.class);
      findByIdQuery.setParameter("entityId", id);
      Nationality entity;
      try
      {
         entity = findByIdQuery.getSingleResult();
      }
      catch (NoResultException nre)
      {
         entity = null;
      }
      entity = dto.fromDTO(entity, em);
      entity = em.merge(entity);
      return Response.noContent().build();
   }
}