"""Módulo de tienda con cálculo de IVA, descuentos y proveedor inyectable.

Autor: Axel Hernandez
"""

from pathlib import Path
import sys
from typing import Protocol

_RAIZ = Path(__file__).resolve().parents[3]
if str(_RAIZ) not in sys.path:
    sys.path.insert(0, str(_RAIZ))

from Sesion4.unitarias.src.ejercicios import Calculadora  # noqa: E402


class ProveedorPrecios(Protocol):
    """Contrato para obtener el precio unitario de un producto."""

    def precio_de(self, producto: str) -> float: ...


class Tienda:
    """Calcula subtotales, totales con IVA y descuentos delegando en Calculadora."""

    IVA_VALUE = 0.16

    def __init__(
        self,
        proveedor: ProveedorPrecios,
        calculadora: Calculadora | None = None,
    ) -> None:
        self._proveedor = proveedor
        self._calculadora = calculadora or Calculadora()

    def subtotal(self, producto: str, cantidad: int) -> float:
        """Calcula el subtotal sin IVA para una cantidad positiva."""
        if cantidad <= 0:
            raise ValueError("La cantidad debe ser positiva")
        precio = self._proveedor.precio_de(producto)
        return self._calculadora.multiplicar(precio, cantidad)

    def total_con_iva(self, producto: str, cantidad: int) -> float:
        """Calcula el total con IVA para una cantidad positiva."""
        subtotal = self.subtotal(producto, cantidad)
        iva = self._calculadora.multiplicar(subtotal, self.IVA_VALUE)
        return self._calculadora.sumar(subtotal, iva)

    def aplicar_descuento(self, monto: float, porcentaje: float) -> float:
        """Aplica un descuento porcentual válido (0 a 100) sobre un monto."""
        if monto < 0:
            raise ValueError("El monto no puede ser negativo")
        if not 0 <= porcentaje <= 100:
            raise ValueError("El descuento debe estar entre 0 y 100")
        rebaja = self._calculadora.porcentaje(monto, porcentaje)
        return self._calculadora.restar(monto, rebaja)

    def total_carrito(
        self,
        items: list[tuple[str, int]],
        descuento: float = 0.0,
    ) -> float:
        """Calcula el total con IVA de múltiples artículos y descuento opcional."""
        if not items:
            raise ValueError("El carrito no puede estar vacío")

        total = 0.0
        for producto, cantidad in items:
            total = self._calculadora.sumar(
                total,
                self.total_con_iva(producto, cantidad),
            )
        if descuento:
            return self.aplicar_descuento(total, descuento)
        return total


class ProveedorCatalogo:
    """Implementación en memoria de ProveedorPrecios para ejecución local."""

    def __init__(self, precios: dict[str, float]) -> None:
        for nombre, precio in precios.items():
            if precio < 0:
                raise ValueError(
                    f"El precio de '{nombre}' no puede ser negativo"
                )
        self._precios = dict(precios)

    def precio_de(self, producto: str) -> float:
        """Devuelve el precio unitario del producto indicado."""
        if producto not in self._precios:
            raise KeyError(f"Producto no encontrado: {producto}")
        return self._precios[producto]


if __name__ == "__main__":
    catalogo = ProveedorCatalogo({"lapiz": 10.0, "cuaderno": 25.0})
    tienda = Tienda(catalogo)
    print("=== Tienda (Cliente: Axel Hernandez) ===")
    total = tienda.total_con_iva("lapiz", 2)
    print(f"Total con IVA (2 x lapiz): ${total:.2f}")
    total_combo = tienda.total_carrito([("lapiz", 2), ("cuaderno", 1)], descuento=10)
    print(f"Total carrito con 10% descuento: ${total_combo:.2f}")
