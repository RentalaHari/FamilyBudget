package com.thymeleaf.repo;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.thymeleaf.entity.UserDetails;

public interface UserRepo extends CrudRepository<UserDetails, Integer> {
	
	public Optional<UserDetails> findByUserName(String name);
	
//	public void updateByUserStatus(Integer id);
	
}
