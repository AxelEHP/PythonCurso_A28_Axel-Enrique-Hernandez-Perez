"""Sesión 2: punto de entrada y resumen de funciones, lambdas, decoradores y generadores.

Autor: Axel Hernandez
"""

from pathlib import Path
import sys

_SESION_2_DIR = Path(__file__).resolve().parent
if str(_SESION_2_DIR) not in sys.path:
    sys.path.insert(0, str(_SESION_2_DIR))

from decorador import procesar_lote, sumar as sumar_con_tiempo  # noqa: E402
from decoradores import main as demo_decoradores  # noqa: E402
from funciones import main as demo_funciones  # noqa: E402
from funciones_avanzadas import main as demo_funciones_avanzadas  # noqa: E402
from generadores import main as demo_generadores  # noqa: E402
from iva import calcular_total  # noqa: E402
from lambdas import main as demo_lambdas  # noqa: E402


def main(nombre: str = "Axel Hernandez") -> None:
    """Ejecuta los ejemplos principales de la Sesión 2."""
    print(f"=== Sesión 2: Funciones y optimización ({nombre}) ===\n")

    print("--- Cálculo de IVA ---")
    print("Total con IVA ($100):", calcular_total(100))

    print("\n--- Funciones ---")
    demo_funciones()

    print("\n--- Funciones avanzadas ---")
    demo_funciones_avanzadas()

    print("\n--- Lambdas ---")
    demo_lambdas()

    print("\n--- Decoradores ---")
    demo_decoradores()
    print("Suma cronometrada:", sumar_con_tiempo(3, 5))
    print("Lote cronometrado:", procesar_lote(10_000))

    print("\n--- Generadores ---")
    demo_generadores()


if __name__ == "__main__":
    main()
