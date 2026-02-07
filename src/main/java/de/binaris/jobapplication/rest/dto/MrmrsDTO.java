package de.binaris.jobapplication.rest.dto;

import java.io.Serializable;
import de.binaris.jobapplication.model.Mrmrs;
import javax.persistence.EntityManager;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class MrmrsDTO implements Serializable
{

   private Long id;
   private String name;

   public MrmrsDTO()
   {
   }

   public MrmrsDTO(final Mrmrs entity)
   {
      if (entity != null)
      {
         this.id = entity.getId();
         this.name = entity.getName();
      }
   }

   public Mrmrs fromDTO(Mrmrs entity, EntityManager em)
   {
      if (entity == null)
      {
         entity = new Mrmrs();
      }
      entity.setName(this.name);
      entity = em.merge(entity);
      return entity;
   }

   public Long getId()
   {
      return this.id;
   }

   public void setId(final Long id)
   {
      this.id = id;
   }

   public String getName()
   {
      return this.name;
   }

   public void setName(final String name)
   {
      this.name = name;
   }
}