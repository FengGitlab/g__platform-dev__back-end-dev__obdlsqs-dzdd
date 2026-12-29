package lab.s2jh.orbita.core.dao.mongo;

import java.io.Serializable;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.NoRepositoryBean;

import lab.s2jh.orbita.core.entity.mongo.MongoBaseEntity;

@NoRepositoryBean
public interface MongoBaseDao<T extends MongoBaseEntity, ID extends Serializable>
	extends
	MongoRepository<T, ID> {
}