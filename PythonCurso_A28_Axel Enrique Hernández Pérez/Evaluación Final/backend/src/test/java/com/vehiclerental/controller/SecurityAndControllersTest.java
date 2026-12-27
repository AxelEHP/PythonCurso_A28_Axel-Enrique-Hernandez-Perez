package com.vehiclerental.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.vehiclerental.config.AppRentalProperties;
import com.vehiclerental.dto.auth.AuthResponseDto;
import com.vehiclerental.dto.auth.EmployeeProfileDto;
import com.vehiclerental.dto.auth.LoginRequestDto;
import com.vehiclerental.dto.rental.RentalCreateRequestDto;
import com.vehiclerental.dto.rental.RentalResponseDto;
import com.vehiclerental.dto.report.AvailabilityReportDto;
import com.vehiclerental.exception.GlobalExceptionHandler;
import com.vehiclerental.exception.VehicleNotAvailableException;
import com.vehiclerental.model.Employee;
import com.vehiclerental.model.enums.EmployeeRole;
import com.vehiclerental.model.enums.RentalStatus;
import com.vehiclerental.model.enums.VehicleStatus;
import com.vehiclerental.security.EmployeeUserDetailsService;
import com.vehiclerental.security.JwtAuthenticationFilter;
import com.vehiclerental.security.JwtService;
import com.vehiclerental.security.RestAccessDeniedHandler;
import com.vehiclerental.security.RestAuthenticationEntryPoint;
import com.vehiclerental.security.SecurityConfig;
import com.vehiclerental.service.AuthService;
import com.vehiclerental.service.CustomerService;
import com.vehiclerental.service.RentalService;
import com.vehiclerental.service.ReportService;
import com.vehiclerental.service.VehicleCategoryService;
import com.vehiclerental.service.VehicleService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {
        AuthController.class,
        CustomerController.class,
        VehicleCategoryController.class,
        VehicleController.class,
        RentalController.class,
        ReportController.class
})
@Import({
        SecurityConfig.class,
        JwtService.class,
        JwtAuthenticationFilter.class,
        RestAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class,
        GlobalExceptionHandler.class
})
@EnableConfigurationProperties(AppRentalProperties.class)
@TestPropertySource(properties = {
        "app.jwt.secret=VmVoaWNsZVJlbnRhbFN5c3RlbVNlY3JldEtleTIwMjZBdXRoRW1wbG95ZWU1MTI=",
        "app.jwt.expiration-ms=3600000",
        "app.cors.allowed-origins=http://localhost:4200"
})
class SecurityAndControllersTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private EmployeeUserDetailsService employeeUserDetailsService;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private CustomerService customerService;

    @MockitoBean
    private VehicleCategoryService vehicleCategoryService;

    @MockitoBean
    private VehicleService vehicleService;

    @MockitoBean
    private RentalService rentalService;

    @MockitoBean
    private ReportService reportService;

    @Test
    void protectedEndpoints_shouldReturn401_whenNoJwtProvided() throws Exception {
        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        mockMvc.perform(get("/api/vehicles"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/rentals"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/reports/rentals/active"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpoints_shouldReturn401_whenJwtIsMalformed() throws Exception {
        mockMvc.perform(get("/api/vehicles")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token.invalido.123"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void protectedEndpoint_shouldReturn403_whenAuthenticatedWithoutEmployeeRole() throws Exception {
        mockMvc.perform(get("/api/vehicles")
                        .with(user("externo").roles("GUEST")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void login_shouldBePublicAndReturnToken_whenCredentialsValid() throws Exception {
        EmployeeProfileDto profile = new EmployeeProfileDto(
                1L, "EMP-001", "Carlos Mendoza Rivera",
                LocalDate.of(1992, 4, 15), "5551234501",
                "carlos.mendoza", EmployeeRole.EMPLOYEE, true
        );
        AuthResponseDto authResponse = new AuthResponseDto("jwt-token-demo", "Bearer", 3600000L, profile);
        when(authService.login(any(LoginRequestDto.class))).thenReturn(authResponse);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "carlos.mendoza",
                                  "password": "Emp2026!"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token-demo"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.employee.role").value("EMPLOYEE"));
    }

    @Test
    void login_shouldReturn401_whenBadCredentials() throws Exception {
        when(authService.login(any(LoginRequestDto.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "carlos.mendoza",
                                  "password": "wrong-password"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void createRental_shouldReturn201_whenValidEmployeeJwtProvided() throws Exception {
        String validToken = issueValidEmployeeToken();
        RentalResponseDto rentalDto = new RentalResponseDto(
                10L, "RNT-2026-ABCD1234",
                1L, "Mariana Lopez", "5541122334",
                1L, "Nissan", "March", 2024, "ABC-101-A", "Económico",
                1L, "EMP-001", "Carlos Mendoza Rivera",
                null, null,
                LocalDate.of(2026, 12, 27), LocalDate.of(2026, 12, 30), null,
                new BigDecimal("650.00"), 3, new BigDecimal("1950.00"),
                BigDecimal.ZERO, null,
                VehicleStatus.AVAILABLE, "Disponible",
                null, null,
                RentalStatus.ACTIVE, "Activa",
                false, 0L, "Prueba JWT", LocalDateTime.now()
        );

        when(rentalService.createRental(any(RentalCreateRequestDto.class), eq("carlos.mendoza")))
                .thenReturn(rentalDto);

        mockMvc.perform(post("/api/rentals")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": 1,
                                  "vehicleId": 1,
                                  "startDate": "2026-12-27",
                                  "expectedEndDate": "2026-12-30",
                                  "notes": "Prueba JWT"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rentalCode").value("RNT-2026-ABCD1234"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void createRental_shouldReturn409Conflict_whenVehicleNotAvailableExceptionThrown() throws Exception {
        String validToken = issueValidEmployeeToken();
        when(rentalService.createRental(any(RentalCreateRequestDto.class), eq("carlos.mendoza")))
                .thenThrow(new VehicleNotAvailableException("Vehiculo con falla mecanica."));

        mockMvc.perform(post("/api/rentals")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": 1,
                                  "vehicleId": 6,
                                  "startDate": "2026-12-27",
                                  "expectedEndDate": "2026-12-30"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Vehiculo con falla mecanica."));
    }

    @Test
    void createCustomer_shouldReturn400WithValidationErrors_whenPayloadInvalid() throws Exception {
        String validToken = issueValidEmployeeToken();

        mockMvc.perform(post("/api/customers")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": null,
                                  "address": "abc",
                                  "birthDate": null,
                                  "phone": "12"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors").isArray())
                .andExpect(jsonPath("$.validationErrors.length()").value(4));
    }

    @Test
    void reportsAvailability_shouldReturn200_whenValidEmployeeJwtProvided() throws Exception {
        String validToken = issueValidEmployeeToken();
        AvailabilityReportDto report = new AvailabilityReportDto(7L, 4L, 1L, 1L, 1L, List.of(), List.of());
        when(reportService.getVehicleAvailability()).thenReturn(report);

        mockMvc.perform(get("/api/reports/vehicles/availability")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVehicles").value(7))
                .andExpect(jsonPath("$.availableCount").value(4));
    }

    private String issueValidEmployeeToken() {
        Employee employee = Employee.builder()
                .id(1L)
                .employeeNumber("EMP-001")
                .fullName("Carlos Mendoza Rivera")
                .username("carlos.mendoza")
                .role(EmployeeRole.EMPLOYEE)
                .active(true)
                .build();

        when(employeeUserDetailsService.loadUserByUsername("carlos.mendoza"))
                .thenReturn(User.builder()
                        .username("carlos.mendoza")
                        .password("$2a$10$hash")
                        .authorities("ROLE_EMPLOYEE")
                        .build());

        return jwtService.generateToken(employee);
    }
}
