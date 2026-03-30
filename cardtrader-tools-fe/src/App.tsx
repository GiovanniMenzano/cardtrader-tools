import { useState } from 'react';
import axios from 'axios';
import { UploadCloud, CheckCircle2, AlertCircle, ArrowRight, Layers, AlertTriangle } from 'lucide-react';

type AppResult = {
	success: boolean;
	message?: string;
	wishlistId?: string;
	title?: string;
	detail?: string;
	type?: string;
};

export default function App() {
	const [cardList, setCardList] = useState('');
	const [listName, setListName] = useState('');
	const [userToken, setUserToken] = useState('');
	const [isLoading, setIsLoading] = useState(false);
	const [result, setResult] = useState<AppResult | null>(null);

	const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
		e.preventDefault();
		if (!cardList.trim()) return;

		setIsLoading(true);
		setResult(null);

		try {
			const response = await axios.post('http://localhost:8080/api/v1/wishlists/import', {
				cardList: cardList,
				listName: listName,
				userToken: userToken
			});

			setResult({
				success: true,
				message: response.data.message,
				wishlistId: response.data.wishlistId
			});
		} catch (err: any) {
			if (err.response?.data) {
				setResult({
					success: false,
					title: err.response.data.title || "Errore durante l'importazione",
					detail: err.response.data.detail || "È richiesto un controllo della lista.",
					type: err.response.data.type
				});
			} else {
				setResult({ 
					success: false, 
					title: 'Errore di connessione',
					detail: 'Impossibile connettersi al server. Verifica che il backend sia in esecuzione sulla porta 8080.' 
				});
			}
		} finally {
			setIsLoading(false);
		}
	};

	const renderResultBanner = () => {
		if (!result) return null;

		const isParserError = result.type === '/errors/parser';
		
		let bannerClass = 'bg-red-50/80 border-t border-slate-200';
		let iconBgClass = 'bg-red-100';
		let iconClass = 'text-red-600';
		let titleClass = 'text-red-900';
		let detailClass = 'text-red-800/90';
		let Icon = AlertCircle;

		if (result.success) {
			bannerClass = 'bg-emerald-50/80 border-t border-slate-200';
			iconBgClass = 'bg-emerald-100';
			iconClass = 'text-emerald-600';
			titleClass = 'text-emerald-900';
			detailClass = 'text-emerald-800/90';
			Icon = CheckCircle2;
		} else if (isParserError) {
			bannerClass = 'bg-orange-50/80 border-t border-slate-200';
			iconBgClass = 'bg-orange-100';
			iconClass = 'text-orange-600';
			titleClass = 'text-orange-900';
			detailClass = 'text-orange-800/90';
			Icon = AlertTriangle;
		}

		return (
			<div className={`${bannerClass} p-6 sm:px-8 transition-colors duration-300`}>
				<div className="flex items-start gap-4">
					<div className="shrink-0">
						<div className={`${iconBgClass} p-2 rounded-full`}>
							<Icon className={`w-6 h-6 ${iconClass}`} />
						</div>
					</div>
					<div className="flex-1">
						<h3 className={`text-base font-bold ${titleClass}`}>
							{result.success ? "Completato con successo!" : (result.title || "Errore")}
						</h3>
						<div className={`mt-1.5 text-sm leading-relaxed ${detailClass} whitespace-pre-wrap`}>
							{result.success ? result.message : result.detail}
						</div>
						
						{result.success && result.wishlistId && (
							<div className="mt-5">
								<a
									href={`https://www.cardtrader.com/wishlists/${result.wishlistId}`}
									target="_blank"
									rel="noopener noreferrer"
									className="inline-flex items-center gap-2 text-sm font-semibold text-white bg-emerald-600 hover:bg-emerald-700 px-5 py-2.5 rounded-lg transition-all shadow-md shadow-emerald-600/20 hover:shadow-emerald-600/40 hover:-translate-y-0.5 active:translate-y-0"
								>
									Apri la Wishlist
									<ArrowRight className="w-4 h-4" />
								</a>
							</div>
						)}
					</div>
				</div>
			</div>
		);
	};

	return (
		<div className="min-h-screen bg-slate-50 flex flex-col font-sans text-slate-900 selection:bg-ct-blue-200">
			
			{/* Header - CardTrader Style */}
			<header className="bg-white border-b border-slate-200 sticky top-0 z-10 shadow-sm">
				<div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between">
					<div className="flex items-center gap-2">
						<div className="bg-ct-blue-600 text-white p-2 rounded-lg shadow-sm">
							<Layers className="w-5 h-5" />
						</div>
						<span className="text-xl font-bold tracking-tight text-slate-800">
							CardTrader <span className="text-ct-blue-600 font-extrabold">Tools</span>
						</span>
					</div>
				</div>
			</header>

			{/* Main Content */}
			<main className="flex-1 w-full max-w-3xl mx-auto px-4 sm:px-6 py-10 fade-in">
				
				<div className="mb-8 text-center sm:text-left">
					<h1 className="text-3xl font-extrabold text-slate-900 tracking-tight sm:text-4xl">
						Importa la tua Wishlist
					</h1>
					<p className="mt-3 text-lg text-slate-600 max-w-2xl">
						Incolla il testo del tuo mazzo, un link Archidekt, oppure un file CSV testuale. 
						Penseremo noi a creare la Wishlist sul tuo account CardTrader.
					</p>
				</div>

				<div className="bg-white shadow-md shadow-slate-200/50 border border-slate-200 rounded-2xl overflow-hidden transition-all duration-300">
					<div className="p-6 sm:p-8">
						<form onSubmit={handleSubmit} className="space-y-6">
							
							{/* Card List Input */}
							<div className="group">
								<label htmlFor="cardList" className="block text-sm font-semibold text-slate-700 mb-2 transition-colors group-focus-within:text-ct-blue-600">
									Lista Carte o URL del Deck
								</label>
								<div className="relative">
									<textarea
										id="cardList"
										required
										value={cardList}
										onChange={(e) => setCardList(e.target.value)}
										placeholder="Esempio: https://archidekt.com/decks/123456&#10;Oppure:&#10;4 Lightning Bolt&#10;4x Black Lotus (LEA)"
										className="block w-full rounded-xl border border-slate-300 shadow-sm focus:border-ct-blue-500 focus:ring-4 focus:ring-ct-blue-500/20 sm:text-sm resize-none h-48 p-4 bg-slate-50 text-slate-800 transition-all outline-none font-mono placeholder:text-slate-400"
									/>
								</div>
								<div className="mt-3 bg-blue-50/50 border border-blue-100 rounded-lg p-3 flex gap-2 items-start text-sm text-slate-600">
									<AlertCircle className="w-5 h-5 text-ct-blue-500 shrink-0 mt-0.5" />
									<p className="leading-relaxed">
										<strong>Moxfield:</strong> incolla direttamente il testo esportato (clicca su Download &gt; Copy to Clipboard). Non supportiamo l'URL perché la loro API è privata.
									</p>
								</div>
							</div>

							{/* Wishlist Name Input */}
							<div className="group">
								<label htmlFor="listName" className="block text-sm font-semibold text-slate-700 mb-2 transition-colors group-focus-within:text-ct-blue-600">
									Nome della Wishlist <span className="text-slate-400 font-normal">(Opzionale)</span>
								</label>
								<input
									id="listName"
									type="text"
									value={listName}
									onChange={(e) => setListName(e.target.value)}
									placeholder="Lascia vuoto per nome automatico"
									className="block w-full rounded-xl border border-slate-300 shadow-sm focus:border-ct-blue-500 focus:ring-4 focus:ring-ct-blue-500/20 sm:text-base p-3.5 bg-slate-50 text-slate-800 transition-all outline-none font-medium placeholder:text-slate-400 placeholder:font-normal"
								/>
							</div>

							{/* User Token Input */}
							<div className="group">
								<label htmlFor="userToken" className="block text-sm font-semibold text-slate-700 mb-2 transition-colors group-focus-within:text-ct-blue-600">
									Token Personale CardTrader <span className="text-slate-400 font-normal">(Opzionale)</span>
								</label>
								<input
									id="userToken"
									type="text"
									value={userToken}
									onChange={(e) => setUserToken(e.target.value)}
									placeholder="Inserisci il tuo token cardtrader personale"
									className="block w-full rounded-xl border border-slate-300 shadow-sm focus:border-ct-blue-500 focus:ring-4 focus:ring-ct-blue-500/20 sm:text-base p-3.5 bg-slate-50 text-slate-800 font-mono transition-all outline-none placeholder:text-slate-400 placeholder:font-sans"
								/>
							</div>

							{/* Submit Button */}
							<div className="pt-4">
								<button
									type="submit"
									disabled={isLoading || !cardList.trim()}
									className="w-full flex justify-center items-center gap-2 py-4 px-4 border border-transparent rounded-xl shadow-lg shadow-ct-blue-500/30 text-base font-semibold text-white bg-ct-blue-600 hover:bg-ct-blue-700 focus:outline-none focus:ring-4 focus:ring-ct-blue-500/50 disabled:opacity-60 disabled:shadow-none disabled:cursor-not-allowed transition-all hover:-translate-y-0.5 active:translate-y-0 duration-200"
								>
									{isLoading ? (
										<>
											<svg className="animate-spin -ml-1 mr-2 h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
												<circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
												<path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
											</svg>
											Importazione in corso...
										</>
									) : (
										<>
											<UploadCloud className="w-5 h-5" />
											Crea Wishlist su CardTrader
										</>
									)}
								</button>
							</div>
						</form>
					</div>
					
					{renderResultBanner()}
				</div>
				
				{/* Footer */}
				<div className="mt-12 mb-8 text-center text-sm font-medium text-slate-400">
					<p>
						Questo tool indipendente non è affiliato ufficialmente con CardTrader.
					</p>
				</div>
			</main>
		</div>
	);
}
