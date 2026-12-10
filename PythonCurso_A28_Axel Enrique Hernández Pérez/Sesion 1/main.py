"""Sesión 1: punto de entrada y resumen de fundamentos de Python.

Autor: Axel Hernandez
"""

from pathlib import Path
import sys

_SESION_1_DIR = Path(__file__).resolve().parent
if str(_SESION_1_DIR) not in sys.path:
    sys.path.insert(0, str(_SESION_1_DIR))

from bucles_avanzados import main as demo_bucles_avanzados  # noqa: E402
from compresiones import main as demo_compresiones  # noqa: E402
from condicionales import main as demo_condicionales  # noqa: E402
from mutables_e_inmutables import (  # noqa: E402
    demostrar_inmutables,
    demostrar_mutables,
)
from operadores import main as demo_operadores  # noqa: E402
from ternarios import main as demo_ternarios  # noqa: E402
from variables import (  # noqa: E402
    demostrar_colecciones_y_none,
    demostrar_tipos_basicos,
)


def main(nombre: str = "Axel Hernandez") -> None:
    """Ejecuta una demostración ordenada de los temas de la Sesión 1."""
    print("Hola Mundo!")
    print(f"=== Sesión 1: Fundamentos de Python ({nombre}) ===\n")

    print("--- Variables y colecciones ---")
    demostrar_tipos_basicos()
    demostrar_colecciones_y_none()

    print("\n--- Operadores ---")
    demo_operadores()

    print("\n--- Mutables e inmutables ---")
    demostrar_inmutables()
    demostrar_mutables()

    print("\n--- Condicionales y ternarios ---")
    demo_condicionales()
    demo_ternarios()

    print("\n--- Bucles avanzados y comprensiones ---")
    demo_bucles_avanzados()
    demo_compresiones()


if __name__ == "__main__":
    main()
