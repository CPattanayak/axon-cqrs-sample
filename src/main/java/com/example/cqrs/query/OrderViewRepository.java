package com.example.cqrs.query;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderViewRepository extends MongoRepository<OrderView, String> {
}
