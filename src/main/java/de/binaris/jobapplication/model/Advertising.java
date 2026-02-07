package de.binaris.jobapplication.model;

import java.io.Serializable;

import javax.persistence.Cacheable;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Cacheable
@Entity
@Table(name = "jobadvertising_source")
public class Advertising implements Serializable {

	private static final long serialVersionUID = 7125765325699126629L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "my_entity_seq_gen_advertising")
	@SequenceGenerator(name = "my_entity_seq_gen_advertising", sequenceName = "sequence_advertising", allocationSize = 1)
	private Long id;

	@NotNull
	@Size(min = 2, max = 80, message = "must be 2-80 letters and spaces")
	private String name;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	
	@Override
	public boolean equals(Object object) {
		if (!(object instanceof Advertising)) {
			return false;
		}
		Advertising castOther = (Advertising) object;
		return id != null ? id.equals(castOther.getId()) : false;
	}

	@Override
	public int hashCode() {
		return id != null ? id.hashCode() : System.identityHashCode(this);
	}

	@Override
	public String toString() {
		return name;
	}
}
