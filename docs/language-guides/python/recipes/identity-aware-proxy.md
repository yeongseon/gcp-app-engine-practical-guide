# Recipe: Protect an App Engine Service with Identity-Aware Proxy

Identity-Aware Proxy is a strong option for internal web apps that should require authenticated users without pushing all access logic into application code.
It adds a Google-managed access layer in front of App Engine.

## Good Fit Scenarios

- internal dashboards
- operator consoles
- admin-only tools
- low-complexity internal apps that still need strong access control

## Access Flow

```mermaid
flowchart LR
A[User] --> B[IAP]
B --> C[App Engine service]
```

## Implementation Steps

1. Enable IAP for the App Engine app.
2. Grant access only to the required users or groups.
3. Read user identity headers in the app if business logic needs them.
4. Test access with an authorized and unauthorized account.

## Identity Considerations

IAP controls who can reach the application.
Your app can still apply finer business authorization once the user identity is known.

## Why Use IAP Here

- centralizes authentication and authorization at the edge
- works well for internal portals and admin tools
- reduces the need for custom session-management logic in simple cases

## Validation Checklist

- IAP is enabled for the App Engine application
- only expected users or groups have access
- unauthorized users are blocked cleanly
- application logs can identify the authenticated user context where appropriate

## Operational Tip

Review IAP access bindings during production access reviews.
The control is only as strong as the user and group assignments behind it.

## Verification

```bash
gcloud iap web get-iam-policy --resource-type=app-engine --project=$PROJECT_ID
```

## Common Failure Modes

- enabling IAP but leaving broad access bindings in place
- assuming IAP replaces all in-app authorization rules
- not documenting the user headers your app logic relies on

## Rollout Tip

Test IAP with both a privileged account and a non-authorized account before announcing the protected URL.

## Scope Reminder

IAP controls access to the app surface.
Your application still owns business-level authorization once the request is inside the service.


## Failure Modes to Watch

- The OAuth consent screen, brand, or client configuration is incomplete, so users cannot finish the IAP login flow.
- IAP is enabled, but the backend service or hostname binding is not the one users actually reach in production.
- Application code trusts identity headers without validating JWT audience, issuer, or signed-header expectations where required.
- Access groups are overly broad or stale, leaving internal tools reachable by users who should no longer have access.

## Validation Steps

1. Enable IAP on the intended App Engine app path and confirm the protected URL is the one real users will access.
2. Test with one authorized identity and one unauthorized identity to verify the login flow and denial behavior end to end.
3. Inspect request headers or JWT validation code to confirm the app reads only the trusted identity information it expects.
4. Review IAP IAM bindings and group membership so access policy matches the actual operator or admin audience.


## Design Notes

- Use IAP for edge authentication, then keep finer business authorization rules explicit inside the application.
- Document the exact hostname, OAuth setup, and trusted identity headers so operational ownership is unambiguous.
- Treat access-group review as part of the design because stale directory membership is a common real-world weakness.
- Log authenticated principal identifiers carefully enough for audits while avoiding unnecessary exposure of user data.

## See Also

- [Custom Domain](./custom-domain.md)
- [Security Model](../../../platform/security-model.md)
- [Networking](../../../platform/networking.md)

## Sources

- [Enabling IAP for App Engine](https://cloud.google.com/iap/docs/enabling-app-engine)
- [Identity-Aware Proxy overview](https://cloud.google.com/iap/docs/concepts-overview)
