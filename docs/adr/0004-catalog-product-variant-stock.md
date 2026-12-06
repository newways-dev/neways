# 0004. Catalog model: product, variant, stock per location

- Status: accepted
- Date: 2026-12-06

## Context

Items are bought and, in a later stage, rented. The same item exists in several sizes and colours and is held in several locations (warehouses in the US and Europe). Descriptions, reviews and wish lists belong to the item as a whole, while price, stock and cart entries belong to a concrete size and colour.

## Options considered

1. One flat `product` table, with each size and colour as a separate product.
2. Normalised model: `product` → `product_variant` → `stock`, where `stock` has one row per variant and location.

## Decision

Option 2.

- `product` holds what is shared: name, brand, description, category.
- `product_variant` is the sellable unit with a unique SKU. Size and colour are plain columns of the variant.
- `stock` has one row per (variant, location) with the quantity. Total availability is the sum over locations.
- Reviews and wish lists refer to the product; cart and order lines refer to the variant.

Variant attributes are columns because the catalogue starts small and size and colour apply to most items. If many category-specific attributes appear later, a JSONB column or a separate attribute table can be added by migration.

## Consequences

- Each fact lives in one place, so changing a description is a single update.
- Some variant columns will stay empty for some categories. We accept that for now.
- Stock will need a reserved quantity later, for rentals and concurrent bookings.

## References

- [Cleverence: ER diagram for online shopping](https://www.cleverence.com/articles/for-business/er-diagram-examples-for-online-shopping-4827/)
- [Fabric: scalable e-commerce data model](https://fabric.inc/blog/commerce/ecommerce-data-model)
