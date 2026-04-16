package com.example.resource;

import com.example.model.Employee;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Path("/employees")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EmployeeResource {

    private static final Map<Long, Employee> store = new ConcurrentHashMap<>();
    private static final AtomicLong idSequence = new AtomicLong(1);

    // CREATE - POST /employees
    @POST
    public Response create(Employee employee) {
        if (employee.getName() == null || employee.getName().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"name is required\"}").build();
        }
        long id = idSequence.getAndIncrement();
        employee.setId(id);
        store.put(id, employee);
        return Response.status(Response.Status.CREATED).entity(employee).build();
    }

    // READ ALL - GET /employees
    @GET
    public List<Employee> list() {
        return new ArrayList<>(store.values());
    }

    // READ ONE - GET /employees/{id}
    @GET
    @Path("/{id}")
    public Response get(@PathParam("id") Long id) {
        Employee employee = store.get(id);
        if (employee == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Employee not found\"}").build();
        }
        return Response.ok(employee).build();
    }

    // UPDATE - PUT /employees/{id}
    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, Employee updated) {
        if (!store.containsKey(id)) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Employee not found\"}").build();
        }
        updated.setId(id);
        store.put(id, updated);
        return Response.ok(updated).build();
    }

    // DELETE - DELETE /employees/{id}
    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        if (store.remove(id) == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Employee not found\"}").build();
        }
        return Response.noContent().build();
    }
}
