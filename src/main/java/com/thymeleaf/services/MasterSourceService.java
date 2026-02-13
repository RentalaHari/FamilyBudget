package com.thymeleaf.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import com.thymeleaf.dao.MasterSourceDao;
import com.thymeleaf.entity.MasterSource;

@Service
public class MasterSourceService {

	@Autowired
	private MasterSourceDao masterSourceDao;

	public Iterable<MasterSource> findBySourceName(String name) {
		return masterSourceDao.findBySourceName(name);
	}
  
	public Optional<MasterSource> findById(Integer id) {
		return masterSourceDao.findById(id);
	}

	public Page<MasterSource> findAll() {

		return masterSourceDao.findAll();
	}

	public MasterSource save(MasterSource masterSource) {
		return masterSourceDao.save(masterSource);
	}

	public MasterSource update(MasterSource masterSource) {
		return masterSourceDao.save(masterSource);
	}

	public void delete(MasterSource masterSource) {
		masterSourceDao.delete(masterSource);
	}

	public void deleteById(Integer id) {
		masterSourceDao.deleteById(id);
	}
	
	public List<MasterSource> getActiveSource(){
		return masterSourceDao.getActiveSourceItems();
	}

}
