# M7 Dashboard: readiness

Owner: Madhusanka (Yeshan)

## Purpose

The Dashboard shows how ready the organisation is for one framework (for example ISO 27001) as a score from 0 to 100. It is an internal indicator, not an official certification result. This note covers the readiness endpoint that supplies the numbers.

## Endpoint

| Action | Endpoint | Allowed roles |
|---|---|---|
| Read readiness for a framework | `GET /api/dashboard/readiness/{framework}` | Any signed-in user |

Source: `ReadinessController.java` and `ReadinessService.java`. The framework is given by its code, for example `ISO27001`.

What the server answers:
- Not signed in: **401 Unauthorized**
- Framework code does not exist: **404 Not Found**

Example response (the numbers are an illustration):

    { "framework": "ISO27001", "requiredControls": 12, "supportedControls": 7, "openGaps": 2, "score": 53.33 }

## How the numbers are counted

- **requiredControls:** controls that are not deleted and are linked to at least one requirement of the framework.
- **supportedControls:** required controls that have at least one evidence item with review status `APPROVED` and a valid-until date of today or later.
- **openGaps:** compliance gaps with status `OPEN` that belong to an assessment of this framework.

## Formula

`score = supportedControls / requiredControls x 100 - 2.5 x openGaps`

The result is kept between 0 and 100. If there are no required controls, the score is 0. The calculation is in `ReadinessCalculator` (penalty constant `PENALTY_PER_OPEN_GAP = 2.5`) and has its own unit tests. A gap is a known weakness that has not been fixed, so each open gap lowers the score.

## Tests

`ReadinessApiTest` covers: anonymous request (401), signed-in request, unknown framework (404), and that the score stays between 0 and 100.

## How to demo

1. **Sign in and read the readiness of ISO 27001.** "I call the readiness endpoint for ISO27001. The server returns the number of required controls, how many are supported by approved evidence, the open gaps and the score."
2. **Change the data and read it again.** "I approve evidence for a control that had none. When I call the endpoint again, supportedControls goes up by one and the score rises."
3. **Ask for a framework that does not exist.** "I call the endpoint with a made-up code. The server answers 404 Not Found."