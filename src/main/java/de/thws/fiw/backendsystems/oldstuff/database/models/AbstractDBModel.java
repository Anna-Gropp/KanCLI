package de.thws.fiw.backendsystems.oldstuff.database.models;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class AbstractDBModel {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private long id;
  private long primaryId;

  public long getId() {
    return this.id;
  }

  public void setId(long id) {
    this.id = id;
  }

  public void setPrimaryId(long primaryId) {
    this.primaryId = primaryId;
  }

  public long getPrimaryId() {
    return this.primaryId;
  }
}
