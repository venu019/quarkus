package org.auth.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.auth.entity.Address;

import java.util.List;

@ApplicationScoped
public class AddressRepository implements PanacheRepository<Address> {

}
