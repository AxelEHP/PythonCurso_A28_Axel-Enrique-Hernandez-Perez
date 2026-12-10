"""Pruebas unitarias para Tienda usando ProveedorFalso y Mock.

Autor: Axel Hernandez
"""

from pathlib import Path
import sys
from unittest.mock import Mock

import pytest

if __name__ == "__main__":
    sys.path.insert(0, str(Path(__file__).resolve().parents[3]))

from Sesion4.unitarias.src.ejercicios import Calculadora  # noqa: E402
from Sesion4.unitarias.src.tienda import (  # noqa: E402
    ProveedorCatalogo,
    Tienda,
)


class ProveedorFalso:
    """Proveedor de precios en memoria para pruebas unitarias."""

    def __init__(self, precios: dict[str, float]) -> None:
        self._precios = precios

    def precio_de(self, producto: str) -> float:
        """Retorna el precio configurado para el producto."""
        return self._precios[producto]


@pytest.fixture
def tienda() -> Tienda:
    """Provee una Tienda configurada con un ProveedorFalso."""
    return Tienda(ProveedorFalso({"lapiz": 10.0, "cuaderno": 25.0}))


def test_subtotal(tienda: Tienda) -> None:
    """Verifica el cálculo del subtotal sin IVA."""
    assert tienda.subtotal("cuaderno", 3) == pytest.approx(75.0)


def test_total_con_iva(tienda: Tienda) -> None:
    """2 lápices a 10 = 20; IVA 16% = 3.2; total = 23.2."""
    assert tienda.total_con_iva("lapiz", 2) == pytest.approx(23.2)


@pytest.mark.parametrize("cantidad", [0, -1, -5])
def test_cantidad_invalida(tienda: Tienda, cantidad: int) -> None:
    """Verifica que una cantidad menor o igual a 0 lance ValueError."""
    with pytest.raises(ValueError, match="cantidad debe ser positiva"):
        tienda.total_con_iva("lapiz", cantidad)


def test_producto_inexistente(tienda: Tienda) -> None:
    """Verifica que consultar un producto inexistente lance KeyError."""
    with pytest.raises(KeyError):
        tienda.total_con_iva("pluma", 1)


def test_tienda_delega_en_la_calculadora() -> None:
    """Verifica mediante Mock que Tienda delega en Calculadora."""
    calc_falsa = Mock(spec=Calculadora)
    calc_falsa.multiplicar.side_effect = [20.0, 3.2]
    calc_falsa.sumar.return_value = 23.2

    tienda_mock = Tienda(ProveedorFalso({"lapiz": 10.0}), calculadora=calc_falsa)
    resultado = tienda_mock.total_con_iva("lapiz", 2)

    calc_falsa.multiplicar.assert_any_call(10.0, 2)
    calc_falsa.sumar.assert_called_once_with(20.0, 3.2)
    assert resultado == 23.2


@pytest.mark.parametrize(
    "monto, descuento, esperado",
    [
        (100.0, 10.0, 90.0),
        (200.0, 0.0, 200.0),
        (150.0, 100.0, 0.0),
    ],
)
def test_aplicar_descuento(
    tienda: Tienda,
    monto: float,
    descuento: float,
    esperado: float,
) -> None:
    """Verifica el cálculo de descuentos válidos."""
    assert tienda.aplicar_descuento(monto, descuento) == pytest.approx(esperado)


@pytest.mark.parametrize("monto, descuento", [(-10.0, 10.0), (100.0, -1.0), (100.0, 105.0)])
def test_aplicar_descuento_invalido(
    tienda: Tienda,
    monto: float,
    descuento: float,
) -> None:
    """Verifica validaciones de monto y porcentaje en aplicar_descuento."""
    with pytest.raises(ValueError):
        tienda.aplicar_descuento(monto, descuento)


def test_total_carrito_con_y_sin_descuento(tienda: Tienda) -> None:
    """Verifica el total con IVA de múltiples artículos y descuento opcional."""
    items = [("lapiz", 2), ("cuaderno", 1)]  # (20 + 25) * 1.16 = 52.2
    assert tienda.total_carrito(items) == pytest.approx(52.2)
    assert tienda.total_carrito(items, descuento=10) == pytest.approx(46.98)


def test_total_carrito_vacio(tienda: Tienda) -> None:
    """Verifica que un carrito vacío lance ValueError."""
    with pytest.raises(ValueError, match="carrito no puede estar vacío"):
        tienda.total_carrito([])


def test_proveedor_catalogo_validaciones() -> None:
    """Verifica consulta exitosa, producto faltante y precios negativos."""
    catalogo = ProveedorCatalogo({"lapiz": 10.0})
    assert catalogo.precio_de("lapiz") == 10.0

    with pytest.raises(KeyError, match="Producto no encontrado"):
        catalogo.precio_de("goma")

    with pytest.raises(ValueError, match="no puede ser negativo"):
        ProveedorCatalogo({"lapiz": -5.0})


if __name__ == "__main__":
    raise SystemExit(pytest.main([__file__, "-v"]))
