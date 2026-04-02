package org.dylan.service;

import org.dylan.dto.request.SchoolRequest;
import org.dylan.dto.response.OrgTreeResponse;
import org.dylan.dto.response.SchoolResponse;

import java.util.List;

public interface SchoolService {

    SchoolResponse create(SchoolRequest request);

    SchoolResponse update(Long id, SchoolRequest request);

    void delete(Long id);

    SchoolResponse getById(Long id);

    List<SchoolResponse> getAll();

    List<SchoolResponse> getAllActive();

    OrgTreeResponse getOrgTree();
}
