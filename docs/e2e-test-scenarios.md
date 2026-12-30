# Myntra non-account end-to-end scenarios

## Scope

This plan covers public browsing and shopping-bag behavior up to bag review. Sign-in/account, checkout, payments, and order lifecycle are excluded. Tests use Selenium, Java, and TestNG with Page Object Model classes. Live inventory, search ranking, pricing, delivery estimates, and markup can change.

## Automated scenarios

| ID | Suite | Scenario | Expected result |
|---|---|---|---|
| E2E-001 | Sanity | Open the homepage and verify search is usable. | Home page and search control are visible. |
| E2E-002 | Sanity | Check primary Men, Women, Kids, Home & Living, and Beauty navigation. | Each department link is visible. |
| E2E-003 | Smoke | Search for blue shirts. | At least one product card appears. |
| E2E-004 | Smoke | Open a women’s dress result. | Product title, price, image, and size choices are visible. |
| E2E-005 | Smoke | Choose an available size, add the product to the bag, then remove it. | Bag shows the added item, then no longer shows it after removal. |
| E2E-006 | Regression | Search men’s shirts, boys’ shirts, girls’ dresses, and women’s kurtis. | Each query returns products. |
| E2E-007 | Regression | Search men’s and women’s clothing, kids’ shoes, handbags, lipstick, and watches. | Each query returns products. |
| E2E-008 | Regression | Replace a search query with another query. | Results update for the replacement query. |
| E2E-009 | Regression | Open the Women department from the home page. | Navigation reaches a Women page. |
| E2E-010 | Regression | Apply the first available Brand filter and clear it. | Filter becomes selected, results remain, and clearing deselects it. |
| E2E-011 | Regression | Sort men’s shirts by price low to high. | Visible product prices are ascending. |
| E2E-012 | Regression | Sort men’s shirts by price high to low. | Visible product prices are descending. |
| E2E-013 | Regression | Combine Brand and Color filters, then remove each individually. | Removing one filter leaves the other selected until it is cleared. |
| E2E-014 | Regression | Search for a query with no matching products. | The query remains visible and Myntra shows either an empty-results message or usable fallback recommendations. |
| E2E-015 | Regression | Search for a partial term and inspect product cards. | Results appear with brand, product name, and price visible. |
| E2E-016 | Regression | Refresh a search results page. | Search results remain available after refresh. |
| E2E-017 | Regression | Navigate from results to a product, then use browser Back and Forward. | Back returns to results; Forward reopens the product. |
| E2E-018 | Regression | Refresh the bag after adding an item. | The bag continues to contain the item for the current browser session. |
| E2E-019 | Regression | Check delivery for a configured six-digit pincode. | Selected product reports delivery within one day. This test skips without the pincode property. |
| E2E-020 | Regression component | Verify available, missing, hidden, disabled, and duplicate size 42 options. | Available size can be selected; unavailable size is reported and never clicked. |

## Not automated in this suite

| ID | Scenario | Expected result |
|---|---|---|
| MAN-001 | Wishlist add/remove and move-to-bag behavior. | Wishlist state persists and a selected item can be moved to the bag. |
| MAN-002 | Apply and clear size, discount, rating, category, and price-range filters. | Results match active filters and return when filters are cleared. |
| MAN-003 | Change a product color or variant. | Selected variant’s images and product information update. |
| MAN-004 | Try invalid and incomplete delivery pincodes. | Validation prevents an invalid or misleading delivery estimate. |
| MAN-005 | Verify bag quantity, subtotal, coupon success/failure, and price-change behavior. | Item counts and totals update accurately; invalid coupons show a clear error. |
| MAN-006 | Exercise mobile viewport, keyboard accessibility, slow loading, and temporary network loss. | Navigation remains usable and loading/error/recovery states are clear. |

Account sign-in, sign-up, checkout, payment, and order lifecycle testing are intentionally excluded. Wishlist changes that require an account are not automated.

## Test artifacts

TestNG `testng.xml` loads `TestArtifactListener`. Failed browser tests save screenshots under `target/test-artifacts/screenshots`; logs are written separately under `target/test-artifacts/logs`.

Run suites from the project root with `mvn -Psanity test`, `mvn -Psmoke test`, or `mvn -Pregression test`. Provide a test pincode with `mvn -Pregression -Dmyntra.pincode=123456 test`. Browser and timeout settings use `-Dbrowser=chrome|edge|firefox` and `-DtimeoutSeconds=25`.
