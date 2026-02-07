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

import de.binaris.jobapplication.model.Advertising;
import de.binaris.jobapplication.rest.dto.AdvertisingDTO;

@Stateless
@Path("/advertisings")
public class AdvertisingEndpoint
{
   @PersistenceContext(unitName = "JobapplicationPU")
   private EntityManager em;

   @POST
   @Consumes("application/json")
   public Response create(AdvertisingDTO dto)
   {
      Advertising entity = dto.fromDTO(null, em);
      em.persist(entity);
      return Response.created(UriBuilder.fromResource(AdvertisingEndpoint.class).path(String.valueOf(entity.getId())).build()).build();
   }

   @DELETE
   @Path("/{id:[0-9][0-9]*}")
   public Response deleteById(@PathParam("id") Long id)
   {
      Advertising entity = em.find(Advertising.class, id);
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
      TypedQuery<Advertising> findByIdQuery = em.createQuery("SELECT DISTINCT a FROM Advertising a WHERE a.id = :entityId ORDER BY a.id", Advertising.class);
      findByIdQuery.setParameter("entityId", id);
      Advertising entity;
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
      AdvertisingDTO dto = new AdvertisingDTO(entity);
      return Response.ok(dto).build();
   }

   @GET
   @Produces("application/json")
   public List<AdvertisingDTO> listAll()
   {
      final List<Advertising> searchResults = em.createQuery("SELECT DISTINCT a FROM Advertising a ORDER BY a.id", Advertising.class).getResultList();
      final List<AdvertisingDTO> results = new ArrayList<AdvertisingDTO>();
      for (Advertising searchResult : searchResults)
      {
         AdvertisingDTO dto = new AdvertisingDTO(searchResult);
         results.add(dto);
      }
      return results;
   }

   @PUT
   @Path("/{id:[0-9][0-9]*}")
   @Consumes("application/json")
   public Response update(@PathParam("id") Long id, AdvertisingDTO dto)
   {
      TypedQuery<Advertising> findByIdQuery = em.createQuery("SELECT DISTINCT a FROM Advertising a WHERE a.id = :entityId ORDER BY a.id", Advertising.class);
      findByIdQuery.setParameter("entityId", id);
      Advertising entity;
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