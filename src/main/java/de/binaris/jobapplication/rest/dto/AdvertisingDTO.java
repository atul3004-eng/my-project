package de.binaris.jobapplication.rest.dto;

import java.io.Serializable;
import de.binaris.jobapplication.model.Advertising;
import javax.persistence.EntityManager;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class AdvertisingDTO implements Serializable
{

   private Long id;
   private String name;

   public AdvertisingDTO()
   {
   }

   public AdvertisingDTO(final Advertising entity)
   {
      if (entity != null)
      {
         this.id = entity.getId();
         this.name = entity.getName();
      }
   }

   public Advertising fromDTO(Advertising entity, EntityManager em)
   {
      if (entity == null)
      {
         entity = new Advertising();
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