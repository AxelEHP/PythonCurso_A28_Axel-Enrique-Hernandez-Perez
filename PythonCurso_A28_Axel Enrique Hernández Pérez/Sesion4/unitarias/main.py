"""Demostración de los ejercicios de la Sesión 4 (paquete unitarias).

Autor: Axel Hernandez
"""

from pathlib import Path
import sys

_RAIZ = Path(__file__).resolve().parents[2]
if str(_RAIZ) not in sys.path:
    sys.path.insert(0, str(_RAIZ))

from Sesion4.unitarias.src.ejercicios import Calculadora  # noqa: E402
from Sesion4.unitarias.src.ejercicios_inyeccion import Container  # noqa: E402
from Sesion4.unitarias.src.tienda import (  # noqa: E402
    ProveedorCatalogo,
    Tienda,
)


def main(usuario: str = "Axel Hernandez") -> None:
    """Ejecuta una demostración de Calculadora, Tienda e inyección DI."""
    print(f"=== Sesión 4 - Unitarias (Autor: {usuario}) ===\n")

    calc = Calculadora()
    print(f"3 + 5 = {calc.sumar(3, 5)}")
    print(f"2 ** 5 = {calc.potencia(2, 5)}")
    print(f"16% de 200 = {calc.porcentaje(200, 16)}")

    catalogo = ProveedorCatalogo({"lapiz": 10.0, "cuaderno": 25.0})
    tienda = Tienda(catalogo, calculadora=calc)
    total_lapiz = tienda.total_con_iva("lapiz", 2)
    total_combo = tienda.total_carrito(
        [("lapiz", 2), ("cuaderno", 1)],
        descuento=10,
    )
    print(f"Total con IVA (2 x lapiz): ${total_lapiz:.2f}")
    print(f"Total carrito (10% desc.): ${total_combo:.2f}")

    container_inyector = Container()
    servicio_orden = container_inyector.service_orden()
    servicio_orden.procesar()


if __name__ == "__main__":
    main()
