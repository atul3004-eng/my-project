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

import de.binaris.jobapplication.model.Mrmrs;
import de.binaris.jobapplication.rest.dto.MrmrsDTO;

@Stateless
@Path("/mrmrss")
public class MrmrsEndpoint
{
   @PersistenceContext(unitName = "JobapplicationPU")
   private EntityManager em;

   @POST
   @Consumes("application/json")
   public Response create(MrmrsDTO dto)
   {
      Mrmrs entity = dto.fromDTO(null, em);
      em.persist(entity);
      return Response.created(UriBuilder.fromResource(MrmrsEndpoint.class).path(String.valueOf(entity.getId())).build()).build();
   }

   @DELETE
   @Path("/{id:[0-9][0-9]*}")
   public Response deleteById(@PathParam("id") Long id)
   {
      Mrmrs entity = em.find(Mrmrs.class, id);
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
      TypedQuery<Mrmrs> findByIdQuery = em.createQuery("SELECT DISTINCT m FROM Mrmrs m WHERE m.id = :entityId ORDER BY m.id", Mrmrs.class);
      findByIdQuery.setParameter("entityId", id);
      Mrmrs entity;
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
      MrmrsDTO dto = new MrmrsDTO(entity);
      return Response.ok(dto).build();
   }

   @GET
   @Produces("application/json")
   public List<MrmrsDTO> listAll()
   {
      final List<Mrmrs> searchResults = em.createQuery("SELECT DISTINCT m FROM Mrmrs m ORDER BY m.id", Mrmrs.class).getResultList();
      final List<MrmrsDTO> results = new ArrayList<MrmrsDTO>();
      for (Mrmrs searchResult : searchResults)
      {
         MrmrsDTO dto = new MrmrsDTO(searchResult);
         results.add(dto);
      }
      return results;
   }

   @PUT
   @Path("/{id:[0-9][0-9]*}")
   @Consumes("application/json")
   public Response update(@PathParam("id") Long id, MrmrsDTO dto)
   {
      TypedQuery<Mrmrs> findByIdQuery = em.createQuery("SELECT DISTINCT m FROM Mrmrs m WHERE m.id = :entityId ORDER BY m.id", Mrmrs.class);
      findByIdQuery.setParameter("entityId", id);
      Mrmrs entity;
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