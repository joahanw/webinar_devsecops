package com.webinar.customer_service.mapper;

import com.webinar.customer_service.dto.GenericResponse;
import com.webinar.customer_service.dto.UserRequest;

import java.util.List;

/**
 *
 * @param <M> Model
 * @param <R> Request
 * @param <S> Response
 */
public interface GenericResponseMapper<M, R, S>{

    M requestToModel (R request);
    S modelToResponse (M model);
    List<S> modelListToResponseList(List<M> model);

    default GenericResponse<S> mapToGenericResponse(M model) {
        return new GenericResponse<>(modelToResponse(model));
    }

    default GenericResponse<List<S>> mapToGenericResponseList(List<M> model) {
        return new GenericResponse<>(modelListToResponseList(model));
    }

}
