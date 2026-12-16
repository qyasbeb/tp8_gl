package bowling;

/**
 * Le 10° tour, différent de tous les autres tours : Il peut avoir trois lancers
 * Il n'a pas de lancer suivant.
 * La classe n'est pas publique, sa visibilité est limitée au package
 */
class DernierTour extends Tour {

	protected int quillesAbattuesLancer3 = 0;

	public DernierTour() {
		this.numero = 10;
		this.suivant = null; // Pas de tour suivant
	}


	@Override
	public boolean enregistreLancer(int nombreDeQuillesAbattues) {
		if (nombreDeQuillesAbattues < 0) {
			throw new IllegalArgumentException("Ne peut pas être négatif");
		}

		boulesLancees++;
		switch (boulesLancees) {
			case 1:
				quillesAbattuesLancer1 = nombreDeQuillesAbattues;
				break;
			case 2:
				quillesAbattuesLancer2 = nombreDeQuillesAbattues;
				break;
			case 3:
				quillesAbattuesLancer3 = nombreDeQuillesAbattues;

				break;
			default:
				throw new IllegalStateException("Trop de lancers dans le dernier tour");
		}
		return !estTermine();
	}

	@Override
	public int bonusPourStrike() {
		return quillesAbattuesLancer1 + quillesAbattuesLancer2;
	}

	@Override
	public int scoreCumule() {
		return quillesAbattuesLancer1 + quillesAbattuesLancer2 + quillesAbattuesLancer3;
	}


	@Override
	public boolean estTermine() {
		return (estUnStrike() || estUnSpare()) ? (boulesLancees == 3) : (boulesLancees == 2);
	}

	@Override
	public String toString() {
		return super.toString() + ", Troisième lancer: " + quillesAbattuesLancer3;
	}
}